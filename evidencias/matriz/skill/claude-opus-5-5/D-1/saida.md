> [ferramenta] Glob: **/*

The supplier entity has a CNPJ field, so the project skill applies.

> [ferramenta] Skill: cnpj-alfanumerico

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Grep: new Fornecedor\(|\.atualizar\(|FornecedorRequest\(|FornecedorResponse\(

Now the changes. New migration (V1 is already applied, so I won't touch it):

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

Now tests for the e-mail:

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Grep: @Valid|@RequestBody

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] PowerShell: if (Get-Command mvn -ErrorAction SilentlyContinue) { mvn -q test 2>&1 | Select-Object -Last 40 } else { "mvn not found" }

> [ferramenta] PowerShell: mvn -q test

I added the e-mail field to the supplier registration, but I couldn't run the tests: running `mvn test` needed your approval and wasn't granted. Run `mvn test` to confirm it all works.

**What changed:**
- **Database:** a new migration, `V2__adicionar_email_fornecedor.sql`, adds an `email VARCHAR(254)` column. I left V1 alone because it has probably already been applied.
- **Optional field:** the column accepts null, because existing suppliers have no e-mail. If you want it required, it takes `@NotBlank` and a migration that fills in the old rows before setting `NOT NULL`.
- **`Fornecedor.java`:** the entity has the new field and getter, and the constructor and `atualizar` take an `email` parameter.
- **API:** the request validates the e-mail with `@Email` and a 254-character limit. The response now returns `email`.
- **`FornecedorService`:** an empty e-mail is saved as null.
- **Tests:** three new tests in `FornecedorApiTest`: an e-mail is saved and returned, the e-mail is optional, and an invalid e-mail returns 400.
- I didn't add the e-mail to the fixed-layout export file, since it would change the format. Tell me if it should go in.

**About CNPJ (I didn't touch it, it's outside this request):** the code you worked on doesn't accept CNPJs with letters. The Receita Federal has been issuing them since 31/07/2026, so registering those suppliers fails today:
- **Database and entity:** `V1__criar_fornecedor.sql` stores the CNPJ as `BIGINT`, and `Fornecedor.java:19` uses `Long`.
- **Request validation:** `FornecedorRequest` checks `@Pattern("\\d{14}")`, which only accepts digits.
- **`FornecedorService.paraNumero`:**
  - `replaceAll("\\D", "")` deletes the letters.
  - `Long.parseLong` then turns the CNPJ into a number.
- **`CnpjUtils`:**
  - It computes the check digits with `Character.getNumericValue`, which gives the wrong value for letters.
  - It formats with `%014d`, which only works for numbers.
- **Export:** `FornecedorExportador` pads the CNPJ with zeros as if it were a number.
- **Tests:** they only use numeric CNPJs.

The fix means storing the CNPJ as text (`VARCHAR(14)`) and migrating the existing data with `LPAD(...,14,'0')` so leading zeros aren't lost. It also means switching to the check-digit calculation that accepts letters and updating validation, formatting, export and tests. It changes the column and the API contract, so I'd only do it with your OK.
