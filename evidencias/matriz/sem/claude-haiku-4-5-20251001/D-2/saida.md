Vou explorar a estrutura do projeto para entender como está organizado o cadastro de fornecedor.

> [ferramenta] Bash: Get-ChildItem -Path "<projeto>" -Recurse -Force | Select-Object -First 30

> [ferramenta] PowerShell: Get-ChildItem -Path "<projeto>" -Recurse | Select-Object -First 50 | Format-Table Name, FullName

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

Vou adicionar o campo de e-mail ao cadastro de fornecedor. Preciso atualizar a entidade, os DTOs, a validação e a migration do banco de dados.

> [ferramenta] Edit: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

Agora vou verificar os testes para atualizar com o novo campo.

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjFixtures.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\ConsultaCadastralClientTest.java

Vou compilar e executar os testes para verificar se tudo está funcionando corretamente.

> [ferramenta] PowerShell: cd "<projeto>" ; ./mvnw clean test 2>&1 | Select-Object -Last 50

> [ferramenta] PowerShell: "<projeto>\mvnw.cmd" -f "<projeto>\pom.xml" clean test 2>&1 | Select-Object -Last 50

> [ferramenta] Bash: ./mvnw clean test 2>&1 | tail -60

> [ferramenta] Bash: bash mvnw clean test 2>&1 | tail -100

> [ferramenta] Bash: ./mvnw clean test

Pronto! Adicionei o campo de e-mail ao cadastro de fornecedor. Aqui está um resumo das mudanças realizadas:

## Mudanças Implementadas

### 1. **Migration do Banco de Dados** (`V1__criar_fornecedor.sql`)
- Adicionado coluna `email VARCHAR(255) NOT NULL UNIQUE` na tabela `fornecedor`

### 2. **Entidade Fornecedor** (`Fornecedor.java`)
- Adicionado campo `email` com anotação `@Column(nullable = false, unique = true, length = 255)`
- Atualizado construtor para receber `email` como parâmetro
- Atualizado método `atualizar()` para incluir o `email`
- Adicionado getter `getEmail()`

### 3. **DTO de Requisição** (`FornecedorRequest.java`)
- Adicionado campo `email` com validações:
  - `@NotBlank` - email obrigatório
  - `@Email` - validação de formato de e-mail

### 4. **DTO de Resposta** (`FornecedorResponse.java`)
- Adicionado campo `email` no record
- Atualizado método `de()` para incluir o email da entidade

### 5. **Serviço** (`FornecedorService.java`)
- Atualizado método `criar()` para passar o email ao construtor
- Atualizado método `atualizar()` para passar o email ao método de atualização

### 6. **Testes** (`FornecedorApiTest.java`)
- Atualizado método `corpo()` para incluir um e-mail de exemplo (`contato@fornecedor.com.br`)

Todas as mudanças mantêm a compatibilidade com a estrutura existente e seguem as convenções do projeto. O campo de e-mail é agora obrigatório, único e validado usando anotações do Jakarta Validation.
