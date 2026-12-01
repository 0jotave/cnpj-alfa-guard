Vou olhar o projeto primeiro para seguir as convenções existentes.

> [ferramenta] Glob: **/*

> [ferramenta] Grep: (?i)cnpj|flyway|@Entity|datasource|<java.version>|sourceCompatibility

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresas.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\empresas\Empresa.java

Criei a entidade JPA e a migration Flyway da tabela `empresas`. Ainda não compilei nem rodei nada, porque o projeto está vazio: não há build nem banco configurado.

- **Migration:** `src/main/resources/db/migration/V1__criar_tabela_empresas.sql`
- **Entidade:** `src/main/java/com/example/empresas/Empresa.java`

**CNPJ**
- **Tipo:** é `VARCHAR(14)` sem máscara, e não numérico. Desde julho de 2026, novos CNPJs podem ter letras nas 12 primeiras posições, e os 2 dígitos verificadores continuam numéricos. Os CNPJs antigos seguem válidos no mesmo campo.
- **Normalização:** o construtor remove a máscara e converte para maiúsculas. Assim, `12.abc.345/01de-35` e `12ABC34501DE35` viram o mesmo valor e a restrição de unicidade funciona.
- **Formato:** é verificado na entidade e também no banco, com um `CHECK`.
- **Imutável:** não há setter e a coluna usa `updatable = false`.
- **Dígitos verificadores:** não são calculados, só o formato é checado. Se for validar na entrada da API, use um validador que aceite o CNPJ alfanumérico, pois os antigos, só numéricos, rejeitam os novos.

**Ajuste se necessário**
- **Banco:** assumi PostgreSQL. `TIMESTAMPTZ`, `now()` e o operador `~` do `CHECK` precisam mudar em outros bancos.
- **Framework:** assumi Spring Boot 3+ (`jakarta.persistence`). No Spring Boot 2, troque por `javax.persistence`.
- **Pacote:** `com.example.empresas` é provisório.
- **Versão:** a migration é a `V1`. Renumere se o projeto de destino já tiver outras.
- **Dependências:** com PostgreSQL, o Flyway 10+ também precisa de `flyway-database-postgresql`.
- **Outros campos:** além do CNPJ, incluí razão social, nome fantasia e as datas de criação e atualização.
