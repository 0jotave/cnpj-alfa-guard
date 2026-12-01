Vou verificar o diretório e as ferramentas Java disponíveis.

> [ferramenta] PowerShell: Get-ChildItem -Force; Get-Command java,javac,mvn,gradle -ErrorAction SilentlyContinue | Select-Object Name,Source; $env:JAVA_HOME; Get-ChildItem "C:\Program Files\Java","C:\Program Files\Eclipse Adoptium","$HOME\.m2","$HOME\.jdks" -ErrorAction SilentlyContinue | Select-Object FullName; java -version; exit 0

> [ferramenta] Bash: pwd; ls -la; which java javac mvn gradle; echo "JH=$JAVA_HOME"; java -version 2>&1; ls "/c/Program Files/Java" "/c/Program Files/Eclipse Adoptium" ~/.m2 ~/.jdks 2>/dev/null; true

> [ferramenta] Bash: ls -la; which java javac mvn gradle; java -version; ls "/c/Program Files/Java" "/c/Program Files/Eclipse Adoptium" <home>/.m2 <home>/.jdks; true

> [ferramenta] Bash: ls -la

> [ferramenta] Bash: which java javac mvn gradle

> [ferramenta] Bash: mvn -version

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\com\example\cnpj\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\com\example\cnpj\ValidadorCnpjTest.java

> [ferramenta] Bash: "/c/Program Files/JetBrains/IntelliJ IDEA 2025.3.3/plugins/maven/lib/maven3/bin/mvn.cmd" -q test

Criei a classe `ValidadorCnpj` e os testes em JUnit 5, mas **não compilei nem rodei nada**. O Maven não está no PATH, e o que vem com o IntelliJ exigia uma aprovação que não foi concedida. Conferi à mão os dígitos dos casos de teste numéricos válidos e usei o exemplo da Receita para o alfanumérico.

Para rodar, abra a pasta no IntelliJ, que reconhece o `pom.xml`, e execute `ValidadorCnpjTest`. Se instalar o Maven, use `mvn test`.

```java
ValidadorCnpj.isValido("11.222.333/0001-81"); // true
ValidadorCnpj.isValido("12ABC34501DE35");     // true (alfanumérico)
ValidadorCnpj.isValido("11222333000182");     // false
```

**Regras que adotei**
- **CNPJ alfanumérico:** é aceito junto com o numérico, porque o novo formato vale desde julho de 2026 (IN RFB 2.229/2024). Os dois últimos caracteres são sempre números.
- **Máscara:** o CNPJ deve vir sem máscara ou com a máscara completa. Máscaras parciais e espaços extras são rejeitados.
- **Letras minúsculas:** são rejeitadas. Se a entrada vier de digitação, aplique `trim()` e `toUpperCase(Locale.ROOT)` antes.
- **CNPJ zerado:** é rejeitado explicitamente, por ser a única sequência de dígitos iguais que passa no cálculo.

A validação cobre só o formato e os dígitos verificadores, sem consultar se o CNPJ existe na Receita.

O projeto está configurado para Java 8 ou superior. JDKs recentes podem avisar que esse alvo é obsoleto; nesse caso, aumente a versão no `pom.xml`. O pacote `com.example.cnpj` é provisório, então troque pelo seu.
