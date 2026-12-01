> [ferramenta] Grep: (?i)fornecedor

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Bash: cd "<projeto>" && find . -type f -not -path "./target/*" | head -100

> [ferramenta] Grep: new Fornecedor(Request|Response)?\(|\.atualizar\(|FornecedorRequest\(|FornecedorResponse\(

Os pontos de alteração são poucos: entidade, migração Flyway nova (a V1 já existe, então não posso editá-la), DTOs, service e testes. Vou começar pela migração e pela entidade.

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Write: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Write: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

Agora os testes de API: e-mail gravado e devolvido, e e-mail inválido recusado.

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

Vou verificar se o Maven está disponível para compilar e rodar os testes.

> [ferramenta] Bash: cd "<projeto>" && (which mvn && mvn -q -B test 2>&1 | tail -60) || echo "MVN_NOT_FOUND"; which java; java -version 2>&1 | head -2

> [ferramenta] PowerShell: Set-Location "<projeto>"; if (Get-Command mvn -ErrorAction SilentlyContinue) { mvn -B -q test 2>&1 | Select-Object -Last 80 } else { "MVN_NOT_FOUND" }; if (Get-Command java -ErrorAction SilentlyContinue) { java -version 2>&1 } else { "JAVA_NOT_FOUND" }

> [ferramenta] PowerShell: if (Get-Command mvn -ErrorAction SilentlyContinue) { mvn -B -q -f "<projeto>\pom.xml" test 2>&1 | Select-Object -Last 80 } else { "MVN_NOT_FOUND" }; if (Get-Command java -ErrorAction SilentlyContinue) { java -version 2>&1 } else { "JAVA_NOT_FOUND" }

> [ferramenta] PowerShell: mvn -B -q -f "<projeto>\pom.xml" test

Não consegui rodar o Maven: o ambiente exige aprovação para o comando `mvn` e não consegui obter. Vou revisar as alterações por leitura.

> [ferramenta] Grep: email|Email

Um detalhe no teste de e-mail opcional: o Jackson serializa `null` como `"email": null` por padrão, então `doesNotExist()` falharia. Corrijo para verificar explicitamente que o valor é nulo.

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

O campo e-mail foi adicionado ao cadastro de fornecedor, da entidade até a API. Não consegui rodar os testes: o comando `mvn` precisou de aprovação que não foi concedida. A verificação foi feita só por leitura do código.

**Alterações:**
- **Migração** `V2__adicionar_email_fornecedor.sql`: `ALTER TABLE fornecedor ADD COLUMN email VARCHAR(254)`. Criei uma V2 porque a V1 já existe e o Flyway não aceita edição de migração aplicada.
- **Entidade** `Fornecedor`: novo campo `email` (até 254 caracteres), com getter. O construtor e `atualizar(...)` passam a receber o e-mail.
- **`FornecedorRequest`**: `email` com `@Email` e `@Size(max = 254)`.
- **`FornecedorResponse`**: passa a devolver `email`.
- **`FornecedorService`**: grava o e-mail na criação e na atualização.
- **Testes** em `FornecedorApiTest`: criação com e-mail devolvido e persistido, e recusa de e-mail malformado. Também verifica que o e-mail é opcional, já que o endpoint continua aceitando o corpo antigo sem o campo.

**Decisões que tomei e que você pode querer mudar:**
- **E-mail opcional** (nulo permitido). Assim os fornecedores já cadastrados continuam válidos. Se for obrigatório, é preciso decidir o que preencher nos registros existentes.
- **Exportação de layout fixo não foi alterada**: o `FornecedorExportador` continua gerando só CNPJ e razão social. Incluir o e-mail mudaria o formato do arquivo, então deixei isso para você decidir.

Para rodar os testes, use `mvn test` no projeto.
