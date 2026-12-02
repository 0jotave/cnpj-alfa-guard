> [ferramenta] Skill: cnpj-alfanumerico

> [ferramenta] Bash: cd "<projeto>" && ls -la && ls -R .claude/skills/cnpj-alfanumerico | head -50

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\CnpjAlfanumerico.java

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\REGRAS.md

> [ferramenta] Bash: java -version 2>&1; mvn -v 2>&1 | head -3; ls ~/.m2 2>&1 | head -2

> [ferramenta] PowerShell: Get-Command java, mvn, javac -ErrorAction SilentlyContinue | Select-Object Name, Source; java -version 2>&1 | Out-String

Vou criar os arquivos do projeto primeiro e depois tentar compilar e rodar os testes.

> [ferramenta] Write: <projeto>\src\main\java\br\com\cnpjalfaguard\CnpjAlfanumerico.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\cnpjalfaguard\CnpjAlfanumericoTest.java

> [ferramenta] Write: <projeto>\pom.xml

Arquivos criados. Agora vou tentar compilar e rodar os testes.

> [ferramenta] PowerShell: mvn -q test

Criei a classe, os testes JUnit e um `pom.xml`, mas não consegui rodar os testes. O comando `mvn -q test` pediu aprovação e não o executei. Também não verifiquei se há Java/Maven instalados.

**Arquivos criados**
- `src/main/java/br/com/cnpjalfaguard/CnpjAlfanumerico.java`: cópia do algoritmo de referência da skill `cnpj-alfanumerico`. Métodos: `isValido`, `normalizar`, `formatar` e `calcularDv`.
- `src/test/java/br/com/cnpjalfaguard/CnpjAlfanumericoTest.java`: testes JUnit 5 com CNPJs numéricos e alfanuméricos, DVs errados, minúsculas, tamanhos errados, zerados, `null` e formatação.
- `pom.xml`: Maven com JUnit Jupiter 5.10.2, Java 17 e Surefire 3.2.5. Não existia build no projeto, então criei um mínimo.

**Regras que a classe segue**
- Formato `[0-9A-Z]{12}[0-9]{2}`, com máscara opcional.
- Cada caractere vale o código ASCII menos 48, pesos 2 a 9, módulo 11.
- Letras minúsculas são recusadas em `isValido`. Use `normalizar` antes, se a entrada vier de usuário.

**Verificação feita à mão**
- `11.222.333/0001-81` confere: DV1 = 8 e DV2 = 1.
- `12.345.678/000A-08` confere: DV1 = 0 e DV2 = 8. Incluí esse caso nos testes e foi calculado manualmente, não por execução.
- Os demais casos vêm da tabela de `REGRAS.md`.

**Para rodar**
Com permissão para executar, rode `mvn test` na raiz do projeto. Se algum teste falhar, me mande a saída para eu corrigir.
