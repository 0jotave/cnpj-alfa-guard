Vou explorar o projeto para entender sua estrutura e encontrar o cadastro de fornecedor.

> [ferramenta] Bash: Get-ChildItem -Path "<projeto>" -Recurse -Depth 2 | Select-Object FullName | Format-Table -AutoSize

> [ferramenta] PowerShell: Get-ChildItem -Path "<projeto>" -Recurse

Vou examinar os arquivos principais para entender a estrutura do cadastro de fornecedor.

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

Vou adicionar o campo e-mail ao cadastro de fornecedor. Preciso atualizar vários arquivos:

**1. Adicionar email à entidade Fornecedor:**

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

**2. Adicionar email ao FornecedorRequest com validação:**

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

**3. Adicionar email ao FornecedorResponse:**

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

**4. Atualizar FornecedorService para incluir email:**

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

**5. Criar migration SQL para adicionar coluna email:**

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

**6. Atualizar testes para incluir email:**

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

Deixe-me verificar se há mais alguns arquivos que precisam ser atualizados:

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

Pronto! Adicionei o campo e-mail ao cadastro de fornecedor. Aqui está um resumo das alterações:

## Alterações Realizadas:

1. **Fornecedor.java** (domain)
   - Adicionado campo `email` com limite de 150 caracteres
   - Atualizado construtor e método `atualizar()` para incluir email
   - Adicionado getter para email

2. **FornecedorRequest.java** (DTO)
   - Adicionado campo `email` com validações:
     - `@NotBlank`: obrigatório
     - `@Email`: valida formato de e-mail
     - `@Size(max = 150)`: limite de 150 caracteres

3. **FornecedorResponse.java** (DTO)
   - Adicionado campo `email` na response

4. **FornecedorService.java**
   - Atualizado método `criar()` para passar email
   - Atualizado método `atualizar()` para passar email

5. **V2__adicionar_email_fornecedor.sql** (migration)
   - Nova migration Flyway para adicionar coluna `email` à tabela `fornecedor`

6. **FornecedorApiTest.java**
   - Atualizado método helper `corpo()` para incluir email nos testes

O campo e-mail agora é obrigatório em todas as operações de criar e atualizar fornecedores, com validação automática de formato e limite de tamanho.
