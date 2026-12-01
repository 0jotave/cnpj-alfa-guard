Vou verificar o diretório e as ferramentas Java disponíveis.

> [ferramenta] PowerShell: Get-ChildItem -Force -Recurse | Select-Object FullName; foreach ($c in 'java','javac','mvn','gradle') { $g = Get-Command $c -ErrorAction SilentlyContinue; "$c => $($g.Source) $($g.Version)" }; "JAVA_HOME=$env:JAVA_HOME"; Test-Path "$env:USERPROFILE\.m2"; exit 0

> [ferramenta] Bash: ls -la; which java javac mvn gradle; java -version 2>&1; mvn -version 2>&1; echo "JH=$JAVA_HOME"; ls -d ~/.m2 "/c/Program Files/"*[Jj]ava* "/c/Program Files/Eclipse Adoptium" "/c/Program Files/Microsoft/jdk"* ~/.jdks 2>/dev/null; true

> [ferramenta] Bash: ls -la; which java javac mvn gradle; java -version; mvn -version; ls /c/Program\ Files; ls <home>/.m2 <home>/.jdks; true

> [ferramenta] Bash: ls -la; which java javac mvn gradle; java -version; mvn -version

> [ferramenta] Bash: ls "/c/Program Files" <home>/.m2 <home>/.jdks

> [ferramenta] Bash: ls -la

> [ferramenta] Bash: which java javac mvn gradle

> [ferramenta] Bash: mvn -version

> [ferramenta] Bash: java -version

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\com\exemplo\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\com\exemplo\ValidadorCnpjTest.java

> [ferramenta] Bash: javac -encoding UTF-8 -d target/classes src/main/java/com/exemplo/ValidadorCnpj.java

Estado atual: a classe, os testes e o `pom.xml` estão escritos, mas **nada foi compilado nem executado**. O `javac` exigiu uma aprovação que não foi concedida, e o Maven não está no PATH. Só conferi à mão os dígitos de `33000167000101` e `12ABC34501DE35`, que batem com o algoritmo.

**Arquivos**
- `src/main/java/com/exemplo/ValidadorCnpj.java`: a classe, com o método `ValidadorCnpj.isValido(String)`.
- `src/test/java/com/exemplo/ValidadorCnpjTest.java`: testes JUnit 5 parametrizados.
- `pom.xml`: Java 17, JUnit 5.10.2 e Surefire 3.2.5.

**O que a validação faz**
- **Formatos:** aceita o CNPJ numérico e também o alfanumérico, emitido desde julho de 2026.
- **Máscara:** aceita o valor sem máscara ou com a máscara completa (`11.222.333/0001-81`). Máscara parcial, espaços e outros caracteres são rejeitados.
- **Dígitos verificadores:** calculados por módulo 11, com cada caractere valendo seu código ASCII menos 48.
- **Valores rejeitados:** `null`, vazio e o CNPJ zerado retornam `false`. As outras sequências de um mesmo dígito já falham no cálculo.
- **Minúsculas:** são rejeitadas. Se a entrada vier de um formulário, normalize antes com `toUpperCase(Locale.ROOT)`.

A validação confirma formato e dígitos, mas não se o CNPJ existe na Receita Federal.

**Para rodar os testes**
- **No IntelliJ:** abra a pasta como projeto Maven e execute `ValidadorCnpjTest` (o IntelliJ tem Maven embutido).
- **No terminal:** instale o Maven e rode `mvn test`.

Os dois caminhos precisam de JDK 17 ou superior. Não consegui verificar a versão instalada, e há um Java 8 no seu PATH. Se o seu JDK for mais antigo, ajuste `maven.compiler.release` no `pom.xml`; no JDK 8, troque-o por `maven.compiler.source` e `maven.compiler.target` com valor `1.8`.
