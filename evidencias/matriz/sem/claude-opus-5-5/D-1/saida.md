> [ferramenta] Glob: **/*

> [ferramenta] Grep: fornecedor|e-?mail

> [ferramenta] Bash: cd src/main; cat java/br/com/exemplo/fornecedores/{domain/Fornecedor,dto/FornecedorRequest,dto/FornecedorResponse,export/FornecedorExportador,service/FornecedorService,service/CnpjUtils,integracao/ConsultaCadastralResponse}.java resources/db/migration/* resources/application.yml

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

Vou criar o campo opcional, para não quebrar os registros e clientes atuais. O layout fixo da exportação fica como está.

> [ferramenta] Bash: set -e
cat > src/main/resources/db/migration/V2__adicionar_email_fornecedor.sql <<'E'
ALTER TABLE fornecedor ADD COLUMN email VARCHAR(254);
E
cd src/main/java/br/com/exemplo/fornecedores
sed -i -e 's/(Long cnpj, String razaoSocial)/(Long cnpj, String razaoSocial, String email)/' \
 -e 's/atualizar(cnpj, razaoSocial);/atualizar(cnpj, razaoSocial, email);/' \
 -e 's/^    private String razaoSocial;/&\n\n    @Column(length = 254)\n    private String email;/' \
 -e 's/^        this.razaoSocial = razaoSocial;/&\n        this.email = email;/' \
 -e 's/^        return razaoSocial;/&\n    }\n\n    public String getEmail() {\n        return email;/' domain/Fornecedor.java
sed -i -e 's/^import jakarta.validation.constraints.NotBlank;/import jakarta.validation.constraints.Email;\n&/' \
 -e 's/^        String razaoSocial) {/        String razaoSocial,\n\n        @Email\n        @Size(max = 254)\n        String email) {/' dto/FornecedorRequest.java
sed -i -e 's/String razaoSocial)/String razaoSocial, String email)/' -e 's/fornecedor.getRazaoSocial());/fornecedor.getRazaoSocial(),\n                fornecedor.getEmail());/' dto/FornecedorResponse.java
sed -i 's/request.razaoSocial())/request.razaoSocial(), request.email())/' service/FornecedorService.java
cat domain/Fornecedor.java dto/FornecedorRe*.java; grep -n 'email' service/FornecedorService.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

O shell foi bloqueado por exigir aprovação, então faço as alterações com as ferramentas de edição.

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] PowerShell: mvn -q test

O campo e-mail está no cadastro de fornecedor, mas **não compilei nem rodei os testes**: o `mvn test` exigia uma aprovação que não foi concedida. Rode `mvn test` antes de integrar.

## O que mudou
- **Banco:** a nova migração `V2__adicionar_email_fornecedor.sql` cria a coluna `email VARCHAR(254)`, que aceita nulo. A V1 não foi alterada.
- **Entidade e serviço:** `Fornecedor` e `FornecedorService` gravam o e-mail na criação e na atualização.
- **API:** `FornecedorRequest` recebe `email`, com formato validado (`@Email`) e máximo de 254 caracteres. `FornecedorResponse` devolve o campo.
- **Testes:** em `FornecedorApiTest`, incluí um teste de criação e atualização com e-mail e outro de rejeição de e-mail inválido (400).

## Como o campo se comporta
- **Opcional:** os fornecedores existentes não têm e-mail, e quem já usa a API continua funcionando. Para torná-lo obrigatório, inclua `@NotBlank` e defina o que fazer com os registros atuais. Hoje uma string vazia (`""`) também é aceita.
- **PUT:** como ele substitui o cadastro inteiro, uma chamada sem `email` apaga o valor salvo. Clientes que ainda não conhecem o campo podem apagá-lo sem querer.
- **Não único:** dois fornecedores podem ter o mesmo e-mail.
- **Exportação:** não incluí o e-mail, porque o arquivo tem layout de posições fixas e mudá-lo pode quebrar quem o lê.

## Fora do escopo: CNPJ alfanumérico
O projeto só aceita CNPJ numérico (`Long`, `BIGINT` e `\d{14}`). Desde julho de 2026, a Receita Federal prevê CNPJs alfanuméricos para novas inscrições, e o cadastro recusaria esses fornecedores. Não mexi nisso, mas vale planejar uma tarefa separada.
