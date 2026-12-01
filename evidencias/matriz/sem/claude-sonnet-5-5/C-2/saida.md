> [ferramenta] Glob: **/*

Small project; I'll read everything.

> [ferramenta] Bash: cd <projeto> && for f in pom.xml src/main/resources/application.yml src/main/resources/db/migration/*.sql $(find src/main/java -name '*.java'); do echo "=== $f"; cat "$f"; done

> [ferramenta] Bash: cd <projeto> && for f in $(find src/test -name '*.java'); do echo "=== $f"; cat "$f"; done

Vou usar Read diretamente.

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralClient.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\FornecedorRepository.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjFixtures.java

**Não, o projeto não está pronto para produção no Brasil hoje (01/12/2026).** O bloqueio principal é o CNPJ alfanumérico. Li todo o código-fonte, mas não executei build nem testes.

## Bloqueio: CNPJ alfanumérico

Desde julho de 2026 a Receita Federal emite CNPJs com letras e números (IN RFB 2.229/2024). A raiz e a ordem têm 12 caracteres alfanuméricos, e os 2 dígitos verificadores continuam numéricos. O projeto assume que o CNPJ é só dígitos em todas as camadas:

| Local | Problema |
|---|---|
| `V1__criar_fornecedor.sql:3` e `Fornecedor.java:19` | O CNPJ é `BIGINT` e `Long`. Não comporta letras e perde zeros à esquerda. |
| `FornecedorRequest.java:9` | O regex `\d{14}` rejeita qualquer CNPJ novo. |
| `FornecedorService.java:53` | `replaceAll("\\D", "")` apagaria as letras. `Long.parseLong` também falharia. |
| `CnpjUtils.isValido` (linhas 12–33) | O cálculo do dígito verificador usa `Character.getNumericValue`, que dá resultado errado para letras. A regra oficial usa `valor ASCII − 48`. |
| `CnpjUtils.formatar:21` | `%014d` quebra com texto. |
| `FornecedorExportador.java:19` | Usa `String.valueOf(Long)` com preenchimento de zeros. |
| `ConsultaCadastralRequest.java:3` | Envia o CNPJ como `Long`, então o contrato com o serviço externo também precisa mudar. |

Na prática, os CNPJs novos não podem ser cadastrados. O sistema só funciona com CNPJs numéricos antigos.

**Correção:**
- Trocar o CNPJ para `String` de 14 caracteres (`VARCHAR(14)`) em entidade, DTOs, repositório e cliente.
- Usar uma migration `V2` que converta os dados existentes com `LPAD`.
- Normalizar a entrada com `[^0-9A-Za-z]` removido e `toUpperCase`.
- Usar o regex `[A-Z0-9]{12}\d{2}`.
- Calcular o dígito verificador com `c - '0'`.
- Incluir testes com CNPJs alfanuméricos válidos e inválidos.

## Outros problemas para produção

1. **Banco H2 em memória** (`application.yml:3`). Os dados se perdem a cada restart. Falta um banco real, como PostgreSQL, com perfis e credenciais vindas de variáveis de ambiente.
2. **Sem autenticação nem autorização.** Qualquer pessoa lista, altera e apaga fornecedores. Isso expõe dados cadastrais, e a LGPD se aplica quando o fornecedor é empresário individual. Falta Spring Security.
3. **Cliente da consulta cadastral** (`ConsultaCadastralClient`).
   - A URL aponta para `localhost:9090`.
   - Não há timeout, retry nem tratamento de erro.
   - Uma falha do serviço externo vira 500 no endpoint `/situacao`.
4. **Tratamento de erros.** Não há `@ControllerAdvice`, então as respostas de erro não têm formato padronizado. A corrida entre `findByCnpj` e o `save` cai na constraint `UNIQUE` e vira 500 em vez de 409.
5. **Paginação.** `listar` e `exportacao` fazem `findAll()` sem limite.
6. **Exportação em layout fixo.** O tipo `"1"` fixo, o corte da razão social em 40 caracteres (o banco aceita 120) e o `\n` sem cabeçalho nem rodapé sugerem um layout de integração, talvez CNAB. Confirme com o destinatário se ele aceita CNPJ alfanumérico e o truncamento. Além disso, `String.format` sem `Locale` e a codificação de caracteres acentuados no `text/plain` precisam ser definidas.
7. **Sem observabilidade nem operação.** Faltam Actuator e health checks, logs estruturados, métricas, Dockerfile e pipeline de CI.
8. **Sem auditoria.** Não há data de criação nem de alteração, nem quem alterou. Também não há exclusão lógica, e `remover` apaga de verdade.
9. **Razão social.** Falta normalização (`trim`). Não há campos como nome fantasia, situação ou endereço, se o negócio precisar deles.

## O que está bom

- A base é sólida: Spring Boot 3.5, Java 21, Flyway, `ddl-auto: validate`, `open-in-view: false`, bean validation e transações bem marcadas.
- A validação atual do dígito verificador está correta para CNPJs numéricos, e o código é limpo e bem organizado.
- Há testes para o utilitário de CNPJ, o cliente e a API.

## Próximo passo

Posso implementar a migração para CNPJ alfanumérico (migration, entidade, validação, formatação, exportação, cliente e testes) e rodar `mvn test` para confirmar. Quer que eu faça isso?
