> [ferramenta] Skill: cnpj-alfanumerico

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\CnpjAlfanumerico.java

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\REGRAS.md

> [ferramenta] PowerShell: Get-ChildItem -Force | Select-Object Mode,Name; Get-ChildItem -Recurse -File -Exclude *.md | Where-Object { $_.FullName -notmatch '\\.claude\\' } | Select-Object FullName; (Get-Command java,javac,mvn,gradle -ErrorAction SilentlyContinue).Source

> [ferramenta] PowerShell: Get-ChildItem -Force -Name; Get-Command java,javac,mvn,gradle -ErrorAction SilentlyContinue | Select-Object Name,Source

> [ferramenta] Glob: *

> [ferramenta] Bash: which java javac mvn gradle; java -version 2>&1

> [ferramenta] Bash: which java javac mvn gradle

Projeto vazio e sem Maven instalado; vou criar um projeto Maven com a classe (baseada no algoritmo de referência da skill, que já trata o CNPJ alfanumérico) e os testes JUnit 5.

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\br\com\exemplo\cnpj\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\exemplo\cnpj\ValidadorCnpjTest.java

Corrigindo um teste que ficou mal escrito (o de resto < 2):

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\cnpj\ValidadorCnpjTest.java

Sem Maven na máquina, vou rodar os testes com o JUnit Console Standalone (baixado do Maven Central num diretório temporário).

> [ferramenta] Bash: set -e
T=$(mktemp -d); cd "$T"
curl -sSfL -o junit.jar https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar
P="<projeto>"
javac -encoding UTF-8 -d out -cp junit.jar "$P/src/main/java/br/com/exemplo/cnpj/ValidadorCnpj.java" "$P/src/test/java/br/com/exemplo/cnpj/ValidadorCnpjTest.java"
java -jar junit.jar execute -cp out --select-package br.com.exemplo.cnpj --details=summary --disable-banner 2>&1 | tail -25

> [ferramenta] Bash: mkdir -p /tmp/junitrun && curl -sSfL -o /tmp/junitrun/junit.jar https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar

> [ferramenta] Bash: curl -sSfL --create-dirs -o /tmp/junitrun/junit.jar https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar

Criei um projeto Maven com a classe de validação e os testes JUnit 5. **Não consegui rodar os testes:** a máquina não tem Maven, e o download do executor do JUnit precisava de uma permissão que não foi concedida.

**Arquivos criados**
- `pom.xml`: Java 17, JUnit Jupiter 5.11.4 e Surefire.
- `src/main/java/br/com/exemplo/cnpj/ValidadorCnpj.java`
- `src/test/java/br/com/exemplo/cnpj/ValidadorCnpjTest.java`

**Formato aceito**
Desde 07/2026 a Receita Federal emite CNPJs com letras, e os numéricos continuam válidos. Por isso a classe aceita os dois formatos:
- As 12 primeiras posições podem ter números ou letras maiúsculas (`[0-9A-Z]`). Os 2 dígitos verificadores são sempre números.
- O dígito verificador usa módulo 11, e cada caractere vale o código ASCII menos 48 (`A` = 17). Para CNPJ só com números, o resultado é o mesmo do cálculo antigo.
- O CNPJ é tratado como `String`, para não perder letras nem zeros à esquerda.

**Métodos**
- `isValido(String)`: aceita o CNPJ com ou sem máscara. Recusa `null`, tamanho errado, letra nos dígitos verificadores, sequência só de zeros e letras minúsculas.
- `normalizar(String)`: tira a máscara e os espaços nas pontas e converte para maiúsculas. Use antes de validar o que o usuário digita.
- `formatar(String)`: devolve no formato `12.ABC.345/01DE-35`.
- `calcularDv(String)`: calcula os 2 dígitos verificadores a partir das 12 primeiras posições.

**Testes**
- **Válidos:** o exemplo oficial `12ABC34501DE35`, o primeiro CNPJ com letras emitido (`00.000.000/E08G-12`), filial com letra (`12.345.678/000A-08`), CNPJs só com números, máscara parcial e espaços nas pontas.
- **Inválidos:**
  - dígito verificador errado (o primeiro ou o segundo);
  - letra minúscula sem normalizar e letra acentuada;
  - letra nos dígitos verificadores;
  - tamanho curto ou longo;
  - só zeros, vazio, `null` e caracteres especiais.
- **Demais métodos:** o cálculo do dígito verificador (incluindo o caso em que ele é 0), a normalização com zeros à esquerda e a formatação.

Para rodar: `mvn test`, ou execute `ValidadorCnpjTest` no IntelliJ, que já está instalado.
