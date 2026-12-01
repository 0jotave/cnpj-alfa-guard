Vou ver o que já existe no projeto antes de criar os arquivos.

> [ferramenta] PowerShell: Get-ChildItem -Recurse -Force | Select-Object -ExpandProperty FullName; Get-Command java,mvn,gradle,docker,psql -ErrorAction SilentlyContinue | Select-Object Name,Version,Source; exit 0

> [ferramenta] Glob: **/*

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresas.sql

> [ferramenta] Write: <projeto>\src\main\java\com\example\empresa\Empresa.java

Criei a entidade JPA e a migration Flyway. **Nada foi compilado nem executado**: o diretório estava vazio, sem `pom.xml` ou `build.gradle`.

- `src/main/java/com/example/empresa/Empresa.java`
- `src/main/resources/db/migration/V1__criar_tabela_empresas.sql`

## Decisões sobre o CNPJ
- **Texto, não número:** desde julho de 2026 a Receita emite CNPJs com letras nas 12 primeiras posições (IN RFB 2.229/2024). Só os 2 dígitos verificadores continuam numéricos. `VARCHAR(14)` aceita os dois formatos e preserva zeros à esquerda.
- **Sem máscara:** a entidade remove `.`, `/`, `-` e espaços e converte para maiúsculas. Assim, `12.abc.345/01de-35` e `12ABC34501DE35` viram o mesmo valor, e a restrição de unicidade funciona.
- **`id` como chave primária:** o CNPJ é único e obrigatório, mas não é a chave, o que evita propagá-lo como chave estrangeira.
- **Formato validado duas vezes:** com `@Pattern` na entidade e com `CHECK` no banco.

## O que assumi
- **Banco:** PostgreSQL. `TIMESTAMPTZ`, `IDENTITY` e o operador `~` precisam de ajuste em MySQL, Oracle ou SQL Server.
- **Stack:** Spring Boot 3 ou superior (`jakarta.*`, Hibernate 6+) com `spring-boot-starter-validation`. No Spring Boot 2, troque para `javax.*`.
- **Nomes e colunas:** troque o pacote `com.example.empresa` pelo seu e o `V1` se já houver migrations. Razão social, nome fantasia e datas são uma base mínima.

## Limitações
- **Dígitos verificadores:** só o formato é validado, então um CNPJ com dígitos errados é aceito. O cálculo agora usa módulo 11 com o valor ASCII de cada caractere menos 48, e validadores antigos, só numéricos, rejeitam os CNPJs novos.
- **Consultas por CNPJ:** a normalização só ocorre ao gravar. Em um `findByCnpj`, passe o valor já sem máscara e em maiúsculas.
