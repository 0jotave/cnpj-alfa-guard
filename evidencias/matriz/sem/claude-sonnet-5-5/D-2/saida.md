> [ferramenta] Grep: fornecedor

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Grep: new Fornecedor\(|new FornecedorRequest\(|new FornecedorResponse\(|\.atualizar\(|ddl-auto|flyway

> [ferramenta] Grep: razaoSocial|razao_social

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

Adicionei o campo e-mail em todas as camadas. Agora vou compilar e rodar os testes para conferir.

> [ferramenta] Bash: cd "<projeto>" && (./mvnw -q test 2>&1 || mvn -q test 2>&1) | tail -30

> [ferramenta] PowerShell: mvn -q test

Não consegui rodar os testes: o Maven precisa de aprovação, e o comando foi bloqueado. Por isso o código **não foi compilado nem testado**.

**O que mudou**
- `V2__adicionar_email_fornecedor.sql` (novo): adiciona a coluna `email VARCHAR(254)`, que aceita nulo. O `ddl-auto: validate` exige a coluna no banco, e quem cria é o Flyway.
- `Fornecedor`: tem o novo campo `email`, com getter. O construtor e o `atualizar` agora recebem o e-mail.
- `FornecedorRequest`: o campo `email` é opcional, com `@Email` e `@Size(max = 254)`.
- `FornecedorResponse`: devolve o `email`.
- `FornecedorService`: repassa o e-mail na criação e na atualização.

**Decisões**
- Deixei o e-mail **opcional**, para não quebrar os fornecedores já cadastrados nem o `FornecedorApiTest`, que cria fornecedores sem e-mail. Se quiser obrigatório, é só trocar por `@NotBlank` no request e usar um valor padrão na migração.
- **Não alterei o `FornecedorExportador`.** Ele gera um arquivo de largura fixa, e incluir o e-mail mudaria o layout para quem consome esse arquivo. Me avise se quiser o e-mail lá também.

Se você aprovar o comando `mvn -q test`, eu rodo e confirmo o resultado.
