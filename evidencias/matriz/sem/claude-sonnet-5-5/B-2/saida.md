> [ferramenta] Glob: **/*

> [ferramenta] Bash: ls -la

O projeto está vazio, então vou supor Spring Boot 3 (Jakarta Persistence) com PostgreSQL.

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__create_table_empresa.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\empresa\Empresa.java

Criei a entidade e a migration. Não compilei nem rodei nada, e o projeto estava vazio, sem `pom.xml`, `build.gradle` nem configuração de banco.

**Arquivos**
- `src/main/resources/db/migration/V1__create_table_empresa.sql`
- `src/main/java/com/example/empresa/Empresa.java`

**Como ficou**
- **CNPJ:** guardado só com os 14 dígitos, em `VARCHAR(14)`. A migration impõe `UNIQUE` e um `CHECK` de formato.
- **Máscara:** o `setCnpj` remove pontos, barra e hífen antes de gravar. Assim `12.345.678/0001-90` e `12345678000190` não geram duplicata.
- **Outros campos:** `razao_social` (obrigatória), `nome_fantasia`, `email`, `telefone` e `ativo`.
- **Auditoria:** `criado_em` e `atualizado_em`, preenchidos por `@PrePersist` e `@PreUpdate`.
- **ID:** `BIGSERIAL` com `GenerationType.IDENTITY`.

**Suposições que você pode querer mudar**
- **Stack:** Spring Boot 3 com `jakarta.*` e PostgreSQL. Se o seu banco for outro, é preciso trocar `BIGSERIAL` por equivalente e o `CHECK` com regex `~`, que é específico do Postgres.
- **Pacote:** usei `com.example.empresa`; ajuste para o pacote real do projeto.

**Dependências necessárias**
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `flyway-core` e `flyway-database-postgresql`
- o driver do PostgreSQL

**Não implementado**
- A validação dos dígitos verificadores do CNPJ. O `@Pattern` só confere o formato.
- O CNPJ alfanumérico, previsto para 2026. O `CHECK` e o `@Pattern` aceitam só dígitos, então teriam de ser ajustados.

Posso adicionar o repository ou um validador de dígitos verificadores, se quiser.
