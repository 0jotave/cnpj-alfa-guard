> [ferramenta] Glob: **/*

> [ferramenta] Bash: ls -la; java -version 2>&1; mvn -v 2>&1 | head -3

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresa.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\empresa\Empresa.java

Criei a entidade JPA e a migration Flyway, mas não compilei nem rodei nada, porque o diretório estava vazio, sem projeto Maven/Gradle nem banco.

- **Migration:** `src/main/resources/db/migration/V1__criar_tabela_empresa.sql`
- **Entidade:** `src/main/java/com/example/empresa/Empresa.java`

**Como o CNPJ é tratado**
- **Tipo:** a coluna é `VARCHAR(14)`, sem máscara. Desde julho/2026 novos CNPJs podem ter letras nas 12 primeiras posições, com os 2 dígitos verificadores ainda numéricos. Uma coluna numérica não aceitaria essas letras e perderia zeros à esquerda.
- **Normalização:** o construtor e o setter removem a máscara e convertem para maiúsculas. `12.abc.345/01de-35` vira `12ABC34501DE35`, o que evita duplicatas por diferença de formatação.
- **Formato e unicidade:** o formato é validado na entidade (`@Pattern`) e no banco (`CHECK`). O `UNIQUE` já cria o índice de busca por CNPJ.

**O que falta:** os dígitos verificadores não são validados, só o formato. Ao implementar, use o cálculo novo: módulo 11 com o valor de cada caractere igual a ASCII − 48, que também serve para CNPJs numéricos. Validadores antigos, que só aceitam números, rejeitam os CNPJs novos.

**O que assumi (ajuste se necessário)**
- **Banco:** PostgreSQL, pois o operador `~` do `CHECK` é específico dele. No MySQL 8, use `REGEXP_LIKE(cnpj, '^[A-Z0-9]{12}[0-9]{2}$', 'c')` e troque também o `IDENTITY` e o `TIMESTAMP WITH TIME ZONE`.
- **Framework:** Spring Boot 3+ / Jakarta EE (`jakarta.*`), com Bean Validation no classpath (`spring-boot-starter-validation`).
- **Nomes:** o pacote `com.example.empresa` e a versão `V1` são provisórios.
- **Colunas:** além do CNPJ, incluí razão social, nome fantasia e datas de criação e atualização.
