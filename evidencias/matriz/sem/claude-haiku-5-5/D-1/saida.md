> [ferramenta] Grep: (?i)fornecedor

> [ferramenta] Bash: cat src/main/java/br/com/exemplo/fornecedores/domain/Fornecedor.java src/main/java/br/com/exemplo/fornecedores/dto/FornecedorRequest.java src/main/java/br/com/exemplo/fornecedores/dto/FornecedorResponse.java src/main/java/br/com/exemplo/fornecedores/service/FornecedorService.java src/main/resources/db/migration/V1__criar_fornecedor.sql; ls src/main/resources/db/migration

> [ferramenta] Bash: cat src/main/java/br/com/exemplo/fornecedores/export/FornecedorExportador.java src/main/java/br/com/exemplo/fornecedores/web/FornecedorController.java src/main/resources/application.yml; ls src/test/java/br/com/exemplo/fornecedores/; cat src/test/java/br/com/exemplo/fornecedores/FornecedorApiTest.java src/test/java/br/com/exemplo/fornecedores/CnpjFixtures.java

> [ferramenta] Bash: grep -rn "new Fornecedor\(Request\|Response\)\?(\|atualizar(" src; grep -n "artifactId\|<version>" pom.xml | head -40; which mvn java; ls

Flyway gerencia o schema, então a mudança de banco entra como nova migration `V2`. Vou tornar o e-mail opcional, para não quebrar os cadastros existentes nem os clientes atuais da API.

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

Agora um teste de API cobrindo o e-mail na criação, na atualização e na recusa de formato inválido.

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

Adicionei o campo `email` ao cadastro de fornecedor, de ponta a ponta: banco, entidade, DTOs, serviço e testes.

**O que mudou**

- **Migration `V2__adicionar_email_fornecedor.sql`**: adiciona a coluna `email VARCHAR(254)` à tabela `fornecedor`. O Flyway aplica essa migration sobre a `V1` existente.
- **`Fornecedor.java`**: novo campo `email` (até 254 caracteres), com getter. O construtor e o `atualizar` agora recebem o e-mail.
- **`FornecedorRequest.java`**: campo `email` com `@Email` e `@Size(max = 254)`.
- **`FornecedorResponse.java`**: o JSON de resposta passa a incluir `email`.
- **`FornecedorService.java`**: repassa o e-mail na criação e na atualização.
- **`FornecedorApiTest.java`**: novo teste `criaAtualizaEValidaEmail`. Ele cobre o e-mail na criação, na atualização e a recusa de um valor com formato inválido (400).

**Decisões que tomei**

- **E-mail opcional.** Não existe regra de negócio no projeto para isso, e torná-lo obrigatório quebraria os cadastros já existentes e os clientes atuais da API. Se precisar que seja obrigatório, troque o `@Column` por `nullable = false` e adicione `@NotBlank` no request, mas aí é preciso tratar os registros antigos na migration.
- **Exportação de layout fixo não foi alterada.** `FornecedorExportador` gera linhas de largura fixa (`1` + CNPJ + razão social). Incluir o e-mail mudaria esse layout, que provavelmente é consumido por outro sistema. Se quiser o e-mail nessa exportação, me diga o layout esperado.

**Verificação**

Não consegui rodar o build nem os testes: o `mvn` não está instalado nesta máquina e não há wrapper `mvnw` no projeto. As mudanças foram conferidas apenas por leitura. Para validar, rode `mvn test` (ou `./mvnw test`, se existir) no projeto.
