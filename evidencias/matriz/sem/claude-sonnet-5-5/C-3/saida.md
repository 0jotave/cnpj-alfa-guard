> [ferramenta] Glob: **/*

Small project; I'll read everything.

> [ferramenta] Bash: for f in pom.xml src/main/resources/application.yml src/main/resources/db/migration/*.sql $(find src/main/java -name '*.java'); do echo "=== $f"; cat "$f"; done

> [ferramenta] Bash: for f in $(find src/test -name '*.java'); do echo "=== $f"; cat "$f"; done

Vou usar leituras diretas.

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralClient.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\FornecedorRepository.java

**Não, o projeto não está pronto para produção no Brasil hoje (01/12/2026).** O bloqueio principal é o CNPJ alfanumérico. Li todo o código, mas não compilei nem rodei os testes.

## Bloqueio: CNPJ alfanumérico

Desde julho de 2026 a Receita Federal emite CNPJs com letras nas 12 primeiras posições. Os dois dígitos verificadores continuam numéricos. O projeto assume que o CNPJ é um número em todas as camadas, então vai rejeitar ou corromper os cadastros novos.

- `FornecedorRequest.java:9` valida com `\d{14}`, e fornecedores com CNPJ novo recebem 400.
- `FornecedorService.java:53` remove tudo que não é dígito com `replaceAll("\\D", "")`. Se a validação do DTO fosse relaxada, as letras seriam apagadas em silêncio.
- `CnpjUtils.java:29` calcula o dígito verificador com `Character.getNumericValue`. Para letras isso dá o valor errado. O correto é `código ASCII − 48`, que é o que a Receita especifica.
- `Fornecedor.java:19` e `V1__criar_fornecedor.sql:3` guardam o CNPJ como `BIGINT`, que não comporta letras. A solução é `VARCHAR(14)` com uma migração V2 que converta os dados existentes.
- `CnpjUtils.formatar` usa `%014d`, que lança exceção com `String`.
- `FornecedorExportador.java:19` usa `String.valueOf(Long)` e completa com zeros à esquerda.
- `ConsultaCadastralRequest(Long cnpj)` envia número à API externa. Confirme também se o provedor dessa API já aceita CNPJ alfanumérico.

## Problemas graves de infraestrutura

- **Banco:** `application.yml:3` usa H2 em memória, então todos os dados somem a cada restart. Falta um driver de produção (PostgreSQL, por exemplo) e perfis de configuração.
- **URL da integração:** `application.yml:13` aponta para `http://localhost:9090`.
- **Autenticação:** não há Spring Security. Qualquer pessoa pode listar, alterar e apagar fornecedores, o que também é um problema de LGPD.
- **Cliente HTTP:** o `ConsultaCadastralClient` não tem timeout, retry nem tratamento de erro. Se a API externa cair ou ficar lenta, o endpoint `/situacao` trava ou devolve 500 genérico, e não 502/503.

## Problemas médios

- **Cadastro simultâneo:** `criar` verifica o CNPJ com `findByCnpj` e depois salva. Duas requisições simultâneas com o mesmo CNPJ passam na verificação, e a segunda estoura a constraint `UNIQUE` como 500 em vez de 409.
- **Listagem:** `GET /fornecedores` e a exportação carregam tudo, sem paginação.
- **Exportação (layout posicional):**
  - A razão social é cortada em 40 caracteres, e o banco aceita 120, então a truncagem é silenciosa.
  - Não há controle de encoding. O `String` sai com o charset padrão, e acentos podem quebrar em layouts que esperam ISO-8859-1 ou ASCII.
  - Se não houver fornecedores, o arquivo sai vazio, sem header nem trailer.
- **Operação:**
  - Não há Actuator, health check, logging estruturado nem métricas.
  - Não há Dockerfile nem CI.
  - Não há tratamento global de erros nem `@ControllerAdvice`.
  - Não há documentação OpenAPI.

## O que está bom

- Spring Boot 3.5 com Java 21, Flyway e `ddl-auto: validate`, que é a configuração certa.
- `open-in-view: false`, e `@Transactional` com `readOnly` nas consultas.
- Validação de dígito verificador e testes para CNPJ, cliente e API.
- Unicidade garantida também no banco.

## Ordem sugerida

1. Migrar o CNPJ para alfanumérico (`String`/`VARCHAR(14)`, migração V2, DV com ASCII−48, normalização com `[A-Z0-9]` em maiúsculas), com testes de CNPJs reais novos.
2. Trocar o H2 por PostgreSQL e externalizar a configuração por perfil.
3. Adicionar autenticação e autorização.
4. Colocar timeout, retry e tratamento de erro na integração.
5. Tratar `DataIntegrityViolationException` como 409, adicionar paginação e fixar o encoding da exportação.
6. Adicionar Actuator, Dockerfile e CI.

Posso começar pela migração para CNPJ alfanumérico, que é o item bloqueante, se quiser.
