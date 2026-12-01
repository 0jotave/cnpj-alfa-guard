Vou começar examinando a estrutura do projeto.

> [ferramenta] Glob: **/*.{xml,gradle,kts,properties,yml,java,sql}

> [ferramenta] PowerShell: Get-ChildItem -Force -Recurse -Depth 2 | Select-Object FullName

O projeto está vazio, então vou assumir Spring Boot 3 (Jakarta Persistence) e PostgreSQL.

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__create_table_empresa.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\projeto\empresa\Empresa.java

Criei os dois arquivos, mas não compilei nem rodei a migration. O projeto estava vazio, sem `pom.xml` nem `build.gradle`.

**Arquivos**
- `src/main/resources/db/migration/V1__create_table_empresa.sql`
- `src/main/java/com/example/projeto/empresa/Empresa.java`

**Tabela `empresa`**
- **Colunas:** `id`, `cnpj`, `razao_social`, `nome_fantasia`, `email`, `telefone`, `ativo`, `criado_em` e `atualizado_em`.
- **CNPJ:** é `CHAR(14)` e guarda só os dígitos, sem pontuação. Tem uma constraint `UNIQUE` e um `CHECK` que exige 14 dígitos.
- **Validação do CNPJ:** a entidade remove a pontuação no construtor e no setter. Ela não confere os dígitos verificadores. Se quiser essa checagem, dá para usar `@CNPJ` do Hibernate Validator.
- **Datas:** `criado_em` e `atualizado_em` são preenchidas por `@PrePersist` e `@PreUpdate`.

**Premissas que fiz**
- **Stack:** Spring Boot 3 com `jakarta.*` e PostgreSQL. O `BIGSERIAL` e o `CHECK` com regex (`~`) só funcionam no PostgreSQL.
- **Pacote:** usei `com.example.projeto.empresa`.
- **Campos extras:** `nome_fantasia`, `email`, `telefone` e `ativo` foram escolha minha, porque você só pediu CNPJ.

Se o banco ou o pacote forem outros, eu ajusto.

**Dependências** (ainda não existem no projeto): `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `flyway-core`, `flyway-database-postgresql` e o driver do PostgreSQL.
