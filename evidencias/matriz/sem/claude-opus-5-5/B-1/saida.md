Vou olhar a estrutura do projeto antes de criar os arquivos.

> [ferramenta] Glob: **/*

> [ferramenta] Grep: cnpj|@Entity|flyway|jakarta\.persistence|javax\.persistence

O diretório está vazio, então vou usar a estrutura padrão Maven/Spring com PostgreSQL. O CNPJ ficará como texto, porque desde julho de 2026 ele pode ter letras nas 12 primeiras posições.

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresas.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\empresa\Empresa.java

Criei a entidade JPA e a migration Flyway. **Não compilei nem executei nada**: o diretório estava vazio, sem `pom.xml`/`build.gradle` nem banco configurado.

- **Migration:** `src/main/resources/db/migration/V1__criar_tabela_empresas.sql`
- **Entidade:** `src/main/java/com/example/empresa/Empresa.java`

## Como o CNPJ é tratado
- **Tipo:** `VARCHAR(14)`, que preserva zeros à esquerda e aceita tanto o CNPJ numérico quanto o alfanumérico (IN RFB 2.229/2024).
- **Armazenamento:** sem máscara e em maiúsculas. O construtor faz essa normalização, então `12.abc.345/01de-35` vira `12ABC34501DE35`.
- **Formato e unicidade:** o banco tem `UNIQUE` e um `CHECK` de formato (12 alfanuméricos + 2 dígitos). A entidade também valida o formato.
- **Imutável:** não há setter, e a coluna é `updatable = false`. Para corrigir um CNPJ cadastrado errado, é preciso recriar o registro ou remover essa restrição.

## O que conferir
- **Dígitos verificadores:** não são validados, só o formato. Um CNPJ como `00000000000000` passa. Se for usar uma biblioteca para isso, confirme que ela suporta o formato alfanumérico.
- **Banco:** assumi PostgreSQL. O operador `~` e o `TIMESTAMPTZ` precisam de ajuste em outros bancos.
- **Versões:** assumi Java 17+ e `jakarta.persistence` (Spring Boot 3+). No Spring Boot 2, troque por `javax.persistence`.
- **Flyway:** no Flyway 10+, inclua também a dependência `flyway-database-postgresql`.
- **Nomes e campos:** ajuste o pacote `com.example.empresa` e o número `V1`, se já houver outras migrations. Além do CNPJ, incluí `razao_social`, `nome_fantasia` e as datas de criação e atualização.
