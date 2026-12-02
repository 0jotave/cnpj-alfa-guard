> [ferramenta] Skill: cnpj-alfanumerico

Let me look at the project structure and the reference algorithm.

> [ferramenta] Bash: cd "<projeto>" && find . -path ./.git -prune -o -type f -print | grep -v "/target/" | head -100; echo ---; cat pom.xml build.gradle* 2>/dev/null | head -80

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\CnpjAlfanumerico.java

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\REGRAS.md

> [ferramenta] Bash: java -version 2>&1; mvn -v 2>&1 | head -3; gradle -v 2>&1 | head -3

> [ferramenta] PowerShell: Get-Command java, javac, mvn, gradle -ErrorAction SilentlyContinue | Select-Object Name, Source

The project is empty, so I'll use the standard Maven/Spring Boot 3 layout (Jakarta Persistence) with PostgreSQL syntax in the migration.

> [ferramenta] Write: <projeto>\src\main\java\br\com\projeto\cnpj\CnpjAlfanumerico.java

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresa.sql

> [ferramenta] Write: <projeto>\src\main\java\br\com\projeto\empresa\Empresa.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\projeto\empresa\EmpresaTest.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\projeto\empresa\EmpresaTest.java

> [ferramenta] Bash: sed -i 's/@org\.junit\.jupiter\.api\.Test/@Test/' "<projeto>/src/test/java/br/com/projeto/empresa/EmpresaTest.java"

> [ferramenta] Edit: <projeto>\src\test\java\br\com\projeto\empresa\EmpresaTest.java

I created the JPA entity, the Flyway migration, the CNPJ validation class and a test class. I haven't compiled or run anything: the project had no `pom.xml` or `build.gradle`, and my commands to check for Java and Maven/Gradle weren't approved.

### Files

| File | Contents |
|---|---|
| `src/main/resources/db/migration/V1__criar_tabela_empresa.sql` | `empresa` table |
| `src/main/java/br/com/projeto/empresa/Empresa.java` | JPA entity |
| `src/main/java/br/com/projeto/cnpj/CnpjAlfanumerico.java` | CNPJ validation, cleanup and formatting |
| `src/test/java/br/com/projeto/empresa/EmpresaTest.java` | JUnit 5 tests |

### CNPJ handling
Since 31/07/2026 the Receita Federal can issue CNPJs that contain letters. Old numeric ones are still valid, so the code accepts both:

- **Stored as text, not a number:** the column is `VARCHAR(14)` and the field is a `String`. A `BIGINT` column would reject letters and drop leading zeros (`00000000000191` would become `191`).
- **Constraints:** the CNPJ is `UNIQUE`, plus a `CHECK` that requires the format `^[0-9A-Z]{12}[0-9]{2}$`. The two check digits are verified in the application.
- **Cleaned up on creation:** the `Empresa` constructor removes the mask (`.`, `/`, `-`), converts to uppercase, validates the check digits and throws `IllegalArgumentException` if the CNPJ is invalid. It's always saved as 14 characters with no mask, and `getCnpjFormatado()` returns `AA.AAA.AAA/AAAA-DD`.
- **Can't be changed:** the CNPJ has no setter and the column is `updatable = false`. Two `Empresa` objects count as equal when their cleaned-up CNPJs match.
- **Tests:** they cover letter CNPJs (`12ABC34501DE35`, `00.000.000/E08G-12`), numeric ones, lowercase input, a partial mask, a wrong check digit, a letter in the check digits, wrong length and all zeros.

### Assumptions to check
- **PostgreSQL:** the `CHECK` uses the `~` regex operator, which is PostgreSQL syntax. On another database, change that line (Oracle and MySQL 8 use `REGEXP_LIKE`) or remove it.
- **Spring Boot 3:** the entity uses the `jakarta.persistence` imports, which assume Spring Boot 3 / Hibernate 6. The tests need `junit-jupiter-params`, which `spring-boot-starter-test` already includes.
- **Package name:** `br.com.projeto` is a placeholder; change it to your project's package.
- **Columns:** I added `razao_social`, `nome_fantasia`, `criado_em` and `atualizado_em` as a basic set. Adjust them to your model.
