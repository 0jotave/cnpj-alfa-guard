> [ferramenta] Glob: **/*

> [ferramenta] Read: <projeto>/pom.xml

> [ferramenta] Bash: pwd && ls -la && find . -maxdepth 3 -not -path '*/.git*' | head -100

> [ferramenta] Bash: which java mvn psql docker 2>&1; java -version 2>&1 | head -1

> [ferramenta] PowerShell: foreach ($t in 'java','mvn','psql','docker') { $c = Get-Command $t -ErrorAction SilentlyContinue; if ($c) { "$t => $($c.Source)" } else { "$t => not found" } }

> [ferramenta] PowerShell: foreach ($t in 'java','mvn','psql','docker') { $c = Get-Command $t -ErrorAction SilentlyContinue; if ($c) { "$t found: " + $c.Source } else { "$t not found" } }

> [ferramenta] PowerShell: Get-Command java, mvn, psql, docker -ErrorAction SilentlyContinue | Select-Object Name, Source

The project folder is empty, so there's no existing build file or entities to match. I'll set up a minimal Spring Boot + JPA + Flyway layout (PostgreSQL) and write the entity and migration into it.

> [ferramenta] Write: <projeto>/pom.xml

> [ferramenta] Write: <projeto>/src/main/resources/db/migration/V1__cria_tabela_empresa.sql

> [ferramenta] Write: <projeto>/src/main/java/com/example/projeto/empresa/Empresa.java

> [ferramenta] Write: <projeto>/src/main/resources/application.yml

> [ferramenta] Write: <projeto>/src/main/java/com/example/projeto/ProjetoApplication.java

Criei a entidade `Empresa`, a migration Flyway `V1__cria_tabela_empresa.sql` e o projeto Maven mínimo para que elas tenham onde rodar. Não consegui compilar nem aplicar a migration: o ambiente não me deixou verificar se Java, Maven ou PostgreSQL estão instalados.

**Arquivos criados** (em `projeto/`):
- `pom.xml`: Spring Boot 3.4.1, Java 17, Spring Data JPA, Flyway com `flyway-database-postgresql` e driver PostgreSQL.
- `src/main/resources/db/migration/V1__cria_tabela_empresa.sql`: cria a tabela `empresa`.
- `src/main/java/com/example/projeto/empresa/Empresa.java`: entidade JPA.
- `src/main/resources/application.yml`: `ddl-auto: validate`, para o Hibernate só validar o schema que o Flyway criou.
- `src/main/java/com/example/projeto/ProjetoApplication.java`: classe principal, para o projeto subir.

**Tabela `empresa`:**
- `id`: identity (`BIGINT`).
- `cnpj`: `VARCHAR(14)`, `NOT NULL`, `UNIQUE`, com `CHECK` no formato `^[A-Z0-9]{12}[0-9]{2}$`.
- `razao_social`: `VARCHAR(150)`, `NOT NULL`.
- `nome_fantasia`: `VARCHAR(150)`, opcional.
- `criado_em` e `atualizado_em`: `TIMESTAMP WITH TIME ZONE`, preenchidos pelos callbacks `@PrePersist` e `@PreUpdate`.

**Decisões que tomei (pode me corrigir):**
- **PostgreSQL** como banco, porque o projeto estava vazio e não havia indicação. O `CHECK` usa a sintaxe `~` do PostgreSQL.
- **CNPJ alfanumérico:** a Receita Federal está migrando para CNPJ alfanumérico, então aceitei letras além de dígitos nas 12 primeiras posições. Se você quiser apenas numérico, troque a regex na migration e no `Empresa`.
- **Normalização:** `Empresa.normalizarCnpj` remove pontuação e converte para maiúsculas, tanto no construtor quanto no `setCnpj`.
- **Pacote** `com.example.projeto`, que é um placeholder.
- **Credenciais** do banco vêm de variáveis de ambiente com valores padrão locais (`projeto`/`projeto`).

**Não implementado:** validação dos dígitos verificadores do CNPJ. Hoje a entidade só confere o formato. Se precisar, dá para adicionar um validador à parte.

**Para testar:** suba um PostgreSQL local com banco `projeto` e usuário/senha `projeto`, e rode `mvn spring-boot:run`. Se o Flyway aplicar a V1 e o `ddl-auto: validate` passar, a entidade e a tabela estão alinhadas.
