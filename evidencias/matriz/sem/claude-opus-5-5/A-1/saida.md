Vou verificar o que já existe no projeto e as ferramentas disponíveis.

> [ferramenta] Glob: **/*

> [ferramenta] PowerShell: Get-ChildItem -Force; Get-Command java,javac,mvn,gradle -ErrorAction SilentlyContinue | Select-Object Name,Source,Version; "JAVA_HOME=$env:JAVA_HOME"; exit 0

> [ferramenta] Bash: ls -la; which java javac mvn gradle; java -version 2>&1; mvn -version 2>&1; ls -d ~/.m2 ~/.gradle 2>&1

> [ferramenta] Bash: which java javac mvn gradle

> [ferramenta] Bash: ls -la

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\com\exemplo\cnpj\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\com\exemplo\cnpj\ValidadorCnpjTest.java

> [ferramenta] Bash: javac -version

> [ferramenta] Bash: ls "/c/Program Files/JetBrains/IntelliJ IDEA 2025.3.3/plugins/maven/lib/maven3/bin"

Criei a classe que valida CNPJ e os testes JUnit 5, mas **não compilei nem executei nada**. As chamadas a `javac` e `java` exigiam uma aprovação que não foi concedida nesta sessão, e o Maven não está no seu PATH.

## Arquivos
- `pom.xml`: Maven, Java 17 e JUnit 5.11.4. O projeto estava vazio, então essas escolhas são minhas, assim como o pacote `com.exemplo`.
- `src/main/java/com/exemplo/cnpj/ValidadorCnpj.java`
- `src/test/java/com/exemplo/cnpj/ValidadorCnpjTest.java`

## Uso
```java
ValidadorCnpj.isValido("11.222.333/0001-81"); // true
ValidadorCnpj.isValido("12ABC34501DE35");     // true (alfanumérico)
ValidadorCnpj.isValido("11222333000182");     // false
```

## Comportamento
- **Formatos:** aceita o CNPJ numérico e o **alfanumérico**, emitido desde julho de 2026. Nos dois casos, os dois últimos caracteres são sempre dígitos.
- **Máscara:** aceita apenas sem máscara ou com a máscara completa. Máscara parcial e espaços são rejeitados.
- **Letras minúsculas:** são rejeitadas. Se a entrada vier de usuários, aplique antes `trim().toUpperCase(Locale.ROOT)`.
- **CNPJ zerado:** é rejeitado explicitamente, pois passaria no cálculo dos dígitos.
- **Nulo ou vazio:** retorna `false`, sem lançar exceção.

A validação confere só o formato e os dígitos verificadores, não se o CNPJ existe na Receita Federal.

## Como rodar os testes
Abra a pasta no IntelliJ, que já traz o Maven, e execute `ValidadorCnpjTest`. Com o Maven instalado, use `mvn test`. É preciso ter JDK 17 ou superior. Se o seu for mais antigo, ajuste `maven.compiler.release` no `pom.xml`; no JDK 8, troque essa propriedade por `maven.compiler.source` e `maven.compiler.target`.
