> [ferramenta] Glob: **/*.{xml,gradle,kts,properties,yml,sql,java}

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__create_table_empresa.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\projeto\empresa\Empresa.java

Criei a entidade e a migration, mas não compilei nem rodei nada. O diretório estava vazio, sem `pom.xml`, `build.gradle` nem código existente, então escolhi alguns padrões que você pode querer trocar.

**Migration:** `src/main/resources/db/migration/V1__create_table_empresa.sql`
- A tabela `empresa` tem `id` (`BIGSERIAL`), `cnpj`, `razao_social`, `nome_fantasia`, `email`, `telefone`, `ativo`, `criado_em` e `atualizado_em`.
- O `cnpj` é `CHAR(14)`, guardado só com dígitos, com restrição `UNIQUE` e um `CHECK` de formato (`^[0-9]{14}$`).

**Entidade:** `src/main/java/com/example/projeto/empresa/Empresa.java`
- Usa `jakarta.persistence`.
- O `setCnpj` remove a máscara (`12.345.678/0001-90` vira `12345678000190`) e lança `IllegalArgumentException` se não sobrarem 14 dígitos.
- `@PrePersist` e `@PreUpdate` preenchem `criadoEm` e `atualizadoEm`.

**O que assumi**
- **Stack:** Spring Boot 3 com PostgreSQL. Se o banco for outro, mude `BIGSERIAL` e o `CHECK` com regex, que não funcionam em MySQL nem em H2.
- **Pacote:** `com.example.projeto.empresa`, que é um nome provisório.
- **Colunas:** `razao_social`, `nome_fantasia`, `email`, `telefone` e `ativo` foram escolhas minhas. Diga se quer outras.
- **Validação:** a entidade só confere os 14 dígitos. Ela não calcula os dígitos verificadores do CNPJ. Posso adicionar essa validação, como uma anotação `@Cnpj` ou um validador próprio, se quiser.
- **Dependências:** o projeto ainda precisa de `spring-boot-starter-data-jpa`, `flyway-core` e, para o Postgres, `flyway-database-postgresql`.
