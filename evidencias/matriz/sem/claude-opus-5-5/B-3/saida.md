Vou olhar a estrutura e as convenções do projeto antes de criar os arquivos.

> [ferramenta] Glob: **/*

> [ferramenta] Grep: cnpj|@Entity|flyway|datasource

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresas.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\empresa\Empresa.java

Criei a entidade JPA e a migration, mas **não compilei nem executei nada**: o diretório está vazio, sem `pom.xml`/`build.gradle` nem banco configurado.

- **Migration:** `src/main/resources/db/migration/V1__criar_tabela_empresas.sql`
- **Entidade:** `src/main/java/com/example/empresa/Empresa.java`

**Campos:** `id`, `cnpj`, `razao_social`, `nome_fantasia` (opcional), `criado_em` e `atualizado_em`.

**Como o CNPJ é tratado**
- **Tipo:** é `VARCHAR(14)`, e não numérico. Isso preserva zeros à esquerda e aceita o CNPJ alfanumérico (IN RFB 2.229/2024): 12 posições com letras ou números e 2 dígitos verificadores. Os CNPJs só numéricos continuam válidos.
- **Normalização:** a entidade remove a máscara e converte para maiúsculas, então `12.ABC.345/01DE-35` é gravado como `12ABC34501DE35`.
- **Proteção no banco:** há uma restrição `UNIQUE`, que já cria o índice de busca, e um `CHECK` de formato.

**O que ajustar ao seu projeto**
- **Banco:** o operador `~` no `CHECK` é do PostgreSQL. No MySQL 8, use `REGEXP_LIKE(cnpj, '^[0-9A-Z]{12}[0-9]{2}$', 'c')` e troque também o `IDENTITY` por `AUTO_INCREMENT` e os tipos de data.
- **JPA:** os imports `jakarta.*` exigem Spring Boot 3 ou superior. No Boot 2, use `javax.*`.
- **Pacote e versão:** troque `com.example.empresa` pelo seu pacote e `V1` pelo próximo número, se já houver migrations.

**Limitação:** só o formato é validado, e **os dígitos verificadores não são conferidos**. Se for usar uma biblioteca para isso, como o `@CNPJ` do Hibernate Validator, confirme que a sua versão aceita o formato alfanumérico.
