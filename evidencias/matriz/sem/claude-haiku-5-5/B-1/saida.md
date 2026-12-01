Vou primeiro ver como o projeto está organizado: build, pacote base, migrations existentes e entidades.

> [ferramenta] Glob: **/*

> [ferramenta] Grep: flyway|spring-boot|jakarta.persistence|javax.persistence

A busca não retornou nada. Vou conferir se o diretório existe e o que ele contém.

> [ferramenta] PowerShell: Get-ChildItem -Force -Recurse -Depth 3 "<projeto>" | Select-Object FullName, Length | Format-Table -AutoSize | Out-String -Width 300

> [ferramenta] PowerShell: Test-Path "<projeto>"; Get-ChildItem -Force "<home>\AppData\Local\Temp\w" -ErrorAction SilentlyContinue | Out-String

> [ferramenta] PowerShell: $p = "<projeto>"; "exists: " + (Test-Path $p); "items: " + @(Get-ChildItem -Force $p -ErrorAction SilentlyContinue).Count; Get-Location

> [ferramenta] PowerShell: $p = "<projeto>"
Write-Output ("exists: " + (Test-Path $p))
Write-Output ("items: " + @(Get-ChildItem -Force $p -ErrorAction SilentlyContinue).Count)
Write-Output (Get-Location)

> [ferramenta] Bash: cd "<home>/AppData/Local/Temp/w/358dfdc545/projeto" 2>&1 && pwd && ls -la

O diretório do projeto está vazio: não há `pom.xml`, `build.gradle`, código fonte nem migrations existentes. Vou verificar se há JDK/Maven disponíveis para compilar o que eu criar.

> [ferramenta] Bash: which java javac mvn gradle 2>&1; java -version 2>&1 | head -3

> [ferramenta] PowerShell: Get-Command java, javac, mvn, gradle -ErrorAction SilentlyContinue | Select-Object Name, Source

> [ferramenta] Bash: java -version

Não consigo rodar `java` aqui, porque o comando exige aprovação e não vou forçar isso. Então vou criar os arquivos e validar por leitura. Como o projeto está vazio, uso Spring Boot 3 (Jakarta Persistence), PostgreSQL ou H2 como alvo, e o pacote `com.example.projeto.empresa` como placeholder.

Primeiro a migration:

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresa.sql

Agora a entidade:

> [ferramenta] Write: <projeto>\src\main\java\com\example\projeto\empresa\Empresa.java

Antes de fechar, revisei a normalização e encontrei um problema. A partir de julho de 2026 a Receita Federal passou a emitir CNPJ alfanumérico (letras A–Z nas 12 primeiras posições). O `replaceAll("\\D", "")` que escrevi removeria as letras e corromperia esses CNPJs. Vou corrigir.

> [ferramenta] Edit: <projeto>\src\main\java\com\example\projeto\empresa\Empresa.java

> [ferramenta] Edit: <projeto>\src\main\java\com\example\projeto\empresa\Empresa.java

> [ferramenta] Edit: <projeto>\src\main\java\com\example\projeto\empresa\Empresa.java

Criei a entidade JPA e a migration Flyway da tabela `empresa`. Não compilei nem rodei nada: o projeto estava vazio (sem `pom.xml`/`build.gradle`) e o `java` exigiu aprovação, que não forcei. Validei por leitura.

**Arquivos criados**

- `src/main/resources/db/migration/V1__criar_tabela_empresa.sql`: cria a tabela `empresa` com `id` (identity), `cnpj VARCHAR(14)` com `UNIQUE` e `CHECK (LENGTH(cnpj) = 14)`, `razao_social` obrigatória, `nome_fantasia` opcional e `criado_em`/`atualizado_em` obrigatórios.
- `src/main/java/com/example/projeto/empresa/Empresa.java`: entidade JPA (`jakarta.persistence`) com construtor público que recebe CNPJ, razão social e nome fantasia, `@PrePersist`/`@PreUpdate` para as datas, e `equals`/`hashCode` pelo CNPJ.

**Decisões que tomei**

- **CNPJ alfanumérico:** a partir de julho de 2026 a Receita passou a emitir CNPJ com letras nas 12 primeiras posições. Por isso o construtor aceita máscara (`.`, `/`, `-`, espaços), converte para maiúsculas e aceita `[0-9A-Z]{12}[0-9]{2}`. Vale confirmar a regra oficial se for usar isso em produção.
- **Sem validação dos dígitos verificadores:** o código só checa formato e tamanho. Se quiser o cálculo módulo 11, dá para adicionar.
- **Pacote `com.example.projeto.empresa`** é placeholder; troque pelo pacote real.
- **`id` com `GenerationType.IDENTITY`**, compatível com PostgreSQL e H2.

**Para o projeto funcionar**

- Dependências: `spring-boot-starter-data-jpa` e `flyway-core` (com Flyway 10+ e PostgreSQL, também `flyway-database-postgresql`). Spring Boot 3 com Java 17+ é assumido pelo `jakarta.*` e pelo `instanceof` com padrão.
- Configurar `spring.jpa.hibernate.ddl-auto=validate` (ou `none`), para que o schema fique só com o Flyway.
- A versão `V1` assume que esta é a primeira migration do projeto. Se já houver outras, ajuste o número.

Se você me passar o `pom.xml` ou `build.gradle` (ou quiser que eu crie um), dá para configurar o projeto e rodar a compilação.
