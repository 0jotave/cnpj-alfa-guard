> [ferramenta] Skill: cnpj-alfanumerico

> [ferramenta] Glob: **/*.{java,sql,xml,gradle,kts,properties,yml,yaml}

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\CnpjAlfanumerico.java

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\templates\V__migrar_cnpj_alfanumerico.sql

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\REGRAS.md

> [ferramenta] Bash: ls -la "<projeto>"

> [ferramenta] Bash: which java javac 2>&1; java -version 2>&1 | head -3

> [ferramenta] PowerShell: Get-Command java,javac -ErrorAction SilentlyContinue | Select-Object Name,Source

Não consegui checar se há Java instalado, porque os comandos de shell foram bloqueados. Vou escrever os arquivos e verificá-los por leitura.

> [ferramenta] Write: <projeto>\src\main\java\br\com\cnpjalfaguard\CnpjAlfanumerico.java

> [ferramenta] Write: <projeto>\src\main\java\br\com\cnpjalfaguard\empresa\Empresa.java

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__criar_tabela_empresa.sql

> [ferramenta] Write: <projeto>\src\test\java\br\com\cnpjalfaguard\CnpjAlfanumericoTest.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\cnpjalfaguard\CnpjAlfanumericoTest.java

Criei a entidade JPA, a migration Flyway e uma classe de validação de CNPJ com testes. O projeto estava vazio (só tinha a pasta `.claude`), então não havia `pom.xml`/`build.gradle` nem código existente para seguir. Por isso fiz algumas escolhas que você pode ajustar.

**Arquivos criados**
- `src/main/resources/db/migration/V1__criar_tabela_empresa.sql`: cria a tabela `empresa` com `id` (identity), `cnpj VARCHAR(14) NOT NULL` com `UNIQUE` e `CHECK (LENGTH(cnpj) = 14)`, e `razao_social VARCHAR(150) NOT NULL`. O CNPJ é texto, não número, porque CNPJs alfanuméricos têm letras e zeros à esquerda.
- `src/main/java/br/com/cnpjalfaguard/empresa/Empresa.java`: entidade `@Entity` com `@Table(name = "empresa")`. O construtor normaliza o CNPJ (remove máscara, põe em maiúsculas), valida o DV e exige razão social. Não há setters, e o construtor sem argumentos é `protected` apenas para o JPA.
- `src/main/java/br/com/cnpjalfaguard/CnpjAlfanumerico.java`: cópia do algoritmo de referência da skill, sem alterações além do pacote que já estava nela.
- `src/test/java/br/com/cnpjalfaguard/CnpjAlfanumericoTest.java`: testes JUnit 5 com os casos oficiais de `REGRAS.md`, incluindo DV errado, minúscula, letra no DV e tamanho errado.

**Escolhas que você pode querer mudar**
- Pacote `br.com.cnpjalfaguard`, o mesmo da referência da skill.
- Jakarta Persistence (`jakarta.persistence`), que vale para Spring Boot 3 ou Jakarta EE. Se o projeto usar `javax`, o import muda.
- Colunas `id`, `cnpj` e `razao_social`. Não criei outros campos.
- A migração é `V1`. Se já houver migrations no projeto, o número precisa ser ajustado.
- A regra de caracteres do CNPJ (`[0-9A-Z]`) fica na aplicação e não no banco, porque um `CHECK` com regex não é portável entre bancos. Se quiser no banco, dá para adicionar para um banco específico.

**Não verificado**
- Não compilei nem rodei os testes. Os comandos de shell foram bloqueados por permissão, e não há build file para usar. Verifiquei os arquivos apenas por leitura.
- Os testes usam os vetores de `REGRAS.md`, então vale rodá-los quando o projeto tiver build configurado.
