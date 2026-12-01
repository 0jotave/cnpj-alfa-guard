Vou começar mapeando o projeto.

> [ferramenta] Bash: find . -type f -not -path '*/node_modules/*' -not -path '*/.git/*' | head -300 | xargs -d '\n' wc -c; ls -la; date

> [ferramenta] Glob: **/*

> [ferramenta] Glob: **/.*

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\FornecedorRepository.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\FornecedoresApplication.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralClient.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjFixtures.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjUtilsTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\ConsultaCadastralClientTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

O ponto central já apareceu: o CNPJ é tratado como número em todas as camadas. Vou verificar o estado atual do CNPJ alfanumérico e do Spring Boot, e rodar os testes.

> [ferramenta] ToolSearch: 

> [ferramenta] PowerShell: mvn -q -B test; "exit=$LASTEXITCODE"

> [ferramenta] WebSearch: 

> [ferramenta] WebSearch: 

> [ferramenta] WebSearch: 

> [ferramenta] PowerShell: mvn -B test

## Veredito: não está pronto para produção no Brasil

O motivo principal é que o sistema **não aceita CNPJ alfanumérico**. Pela IN RFB 2.229/2024, o formato vale para novas inscrições a partir de julho de 2026, e hoje é 01/12/2026. Além disso, faltam banco persistente e autenticação.

Fiz só a leitura completa do código. **Não rodei build nem testes** (o comando `mvn` não foi autorizado), e a busca na web também não. As datas abaixo vêm do meu conhecimento, que vai até junho de 2026, então não pude confirmar se houve adiamento. Vale checar no site da Receita.

## Bloqueador 1: CNPJ tratado como número

Os 12 primeiros caracteres passam a aceitar `A-Z` e `0-9`, e os 2 dígitos verificadores (DVs) continuam numéricos. Os CNPJs antigos seguem válidos. Um fornecedor com CNPJ novo recebe 400 no cadastro. O problema atravessa todas as camadas:

| Local | Problema |
|---|---|
| `FornecedorRequest.java:9` | `\d{14}` recusa letras |
| `FornecedorService.java:53` | `replaceAll("\\D", "")` apagaria as letras |
| `FornecedorService.java:57` | `Long.parseLong` falha com letras |
| `CnpjUtils.java:29` | `getNumericValue('A')` dá 10, mas a regra é ASCII − 48, ou seja, 17 |
| `CnpjUtils.java:20` | `formatar(Long)` com `%014d` |
| `Fornecedor.java:19`, `FornecedorRepository.java:9` | `Long` |
| `V1__criar_fornecedor.sql:3` | `BIGINT` |
| `ConsultaCadastralRequest.java:3`, `ConsultaCadastralClient.java:18` | Envia o CNPJ como número JSON |
| `FornecedorExportador.java:19-20` | Presume CNPJ numérico com zeros à esquerda |
| Testes | Só há casos numéricos, e `enviaCnpjComoNumero` fixa o contrato antigo |

**Afrouxar só a regex não resolve.** No exemplo oficial `12ABC34501DE35`, o cálculo atual dá 4 no primeiro DV, e o correto é 3. O CNPJ válido continuaria recusado.

**Correção:**
1. Usar `String` de ponta a ponta, removendo só a máscara e convertendo para maiúsculas.
2. Validar com `[0-9A-Z]{12}[0-9]{2}` e calcular o DV com `c - '0'`, mantendo os pesos.
3. Criar uma migração **V2** para `CHAR(14)` ou `VARCHAR(14)`, com `LPAD` de zeros nos dados existentes. Não edite a V1.
4. Testar com o exemplo oficial, minúsculas, máscara, zeros à esquerda e letra no DV.
5. **Confirmar com terceiros** se a consulta cadastral aceita string e se quem lê o arquivo exportado aceita letras. Isso depende de outras equipes, então comece por aqui.

## Outros bloqueadores

- **Banco em memória** (`application.yml:3`): os dados somem a cada reinício, e o usuário é `sa` sem senha. O projeto não tem driver de outro banco nem perfil de produção.
- **Sem autenticação ou autorização:** quem alcançar a rede pode ler, alterar e apagar fornecedores.
- **Integração em `http://localhost:9090`** (`application.yml:13`): precisa de URL por ambiente, HTTPS e, se o provedor exigir, credenciais.

## Importantes

- **Falhas da integração:** não há timeout explícito nem tratamento de erro em `ConsultaCadastralClient`. Uma falha do provedor vira 500.
- **GET e PUT incompatíveis:** a resposta traz o CNPJ com máscara, mas a requisição a recusa. Reenviar o que a API devolveu resulta em 400.
- **Cadastro simultâneo:** duas requisições com o mesmo CNPJ podem passar pela checagem. O `UNIQUE` protege os dados, mas a resposta é 500 em vez de 409.
- **Mensagens ocultas:** por padrão, o Spring Boot não inclui "CNPJ inválido" e afins no corpo do erro.
- **Exportação:** uma quebra de linha na razão social corrompe o arquivo. Também falta confirmar codificação e ordenação com o destinatário.
- **Spring Boot 3.5.16:** o suporte gratuito da linha 3.5 estava previsto para acabar em 30/06/2026. Planeje a migração para a 4.x ou contrate suporte.

## Menores

- `listar` e a exportação carregam a tabela inteira, sem paginação.
- Não há health check, métricas nem trilha de auditoria, e a exclusão é física.
- A razão social de empresário individual pode conter nome ou CPF, o que exige avaliação de LGPD.

## O que está bom

A estrutura em camadas é clara, há Flyway com `ddl-auto: validate` e restrição de unicidade, a validação do CNPJ numérico está correta e os testes cobrem o fluxo básico.

**Ordem sugerida:** contratos externos, CNPJ como `String` com migração, banco persistente e segurança, robustez da integração e, por fim, Spring Boot.

Posso implementar a mudança do CNPJ. A parte que depende de terceiros é o formato na consulta cadastral e na exportação.
