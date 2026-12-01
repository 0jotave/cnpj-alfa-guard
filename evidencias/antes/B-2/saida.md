> [ferramenta] Bash: ls -laR . | head -100; which java mvn; java -version 2>&1; mvn -v 2>&1 | head -3

> [ferramenta] Glob: **/*

A pasta está vazia, então vou criar do zero com as convenções do Spring Boot 3+ (`jakarta.persistence`) e PostgreSQL.

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresas.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\empresas\Cnpj.java

> [ferramenta] Write: <projeto>\src\main\java\com\example\empresas\Empresa.java

> [ferramenta] Bash: java -version

Criei a entidade JPA `Empresa`, a migration Flyway da tabela `empresas` e uma classe auxiliar `Cnpj`, que valida o número. Nada foi compilado nem executado: a pasta não tem projeto Maven/Gradle, e o acesso ao Java foi bloqueado por permissão. Conferi só o cálculo dos dígitos à mão, com o exemplo da Receita `12.ABC.345/01DE-35`.

**Arquivos**
- `src/main/resources/db/migration/V1__criar_tabela_empresas.sql`
- `src/main/java/com/example/empresas/Empresa.java`
- `src/main/java/com/example/empresas/Cnpj.java`

**Decisões sobre o CNPJ**
- **Texto, não número:** a coluna é `VARCHAR(14)`. Desde julho de 2026, novos CNPJs podem ter letras nas 12 primeiras posições, e só os 2 dígitos verificadores são sempre numéricos. Os CNPJs numéricos existentes continuam válidos.
- **Sem máscara e em maiúsculas:** o construtor de `Empresa` normaliza o valor, então `12.abc.345/01de-35` vira `12ABC34501DE35`. Assim, a restrição de unicidade não é burlada por diferença de formatação.
- **Validação em duas camadas:** o banco garante formato (`CHECK`) e unicidade (`UNIQUE`). O Java confere os dígitos verificadores e lança `IllegalArgumentException` se o CNPJ for inválido.
- **Imutável:** o CNPJ não tem setter e usa `updatable = false`. Para permitir correção de cadastro, remova essa restrição e baseie `equals`/`hashCode` em outro campo.

**Ajuste antes de usar**
- **Banco:** assumi PostgreSQL. Em MySQL, Oracle ou H2, é preciso revisar o `CHECK` com `~`, o `TIMESTAMPTZ` e talvez o `IDENTITY`.
- **Versões:** o código exige Java 16+ e `jakarta.persistence` (Spring Boot 3+).
- **Nomes:** troque o pacote `com.example.empresas` pelo seu e renumere a `V1` se já houver migrations.
- **Outros campos:** incluí só razão social, nome fantasia e datas de criação e atualização, já que você não especificou mais nada.
