Vou verificar o diretório e as ferramentas Java disponíveis.

> [ferramenta] PowerShell: Get-ChildItem -Force; foreach ($c in 'java','javac','mvn','gradle') { $x = Get-Command $c -ErrorAction SilentlyContinue; "$c => $($x.Source)" }; if (Get-Command java -ErrorAction SilentlyContinue) { cmd /c "java -version 2>&1" }; "M2: $(Test-Path $HOME\.m2\repository)"; "JAVA_HOME: $env:JAVA_HOME"; exit 0

> [ferramenta] Bash: ls -la; which java javac mvn gradle; java -version 2>&1; mvn -version 2>&1; echo "JAVA_HOME=$JAVA_HOME"; ls ~/.m2/repository 2>&1; ls "/c/Program Files/Java" "/c/Program Files/Eclipse Adoptium" ~/.jdks 2>&1; true

> [ferramenta] Bash: ls -la

> [ferramenta] Bash: java -version

> [ferramenta] Bash: mvn -version

> [ferramenta] Bash: gradle -version

> [ferramenta] Bash: ls "/c/Program Files/Java" "/c/Program Files/Eclipse Adoptium" "/c/Program Files/Microsoft"

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\br\com\exemplo\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\exemplo\ValidadorCnpjTest.java

> [ferramenta] Bash: mvn -q test

Criei a classe `ValidadorCnpj` e os testes JUnit 5, num projeto Maven para Java 11 ou superior. **Ainda não compilei nem rodei os testes**, porque o ambiente bloqueou a execução de `mvn` e `java`. Conferi à mão os dígitos verificadores dos CNPJs válidos usados nos testes.

Para executar os testes:

```
mvn test
```

Para usar a classe:

```java
ValidadorCnpj.isValido("11.222.333/0001-81"); // true
ValidadorCnpj.isValido("12.ABC.345/01DE-35"); // true (alfanumérico)
ValidadorCnpj.isValido("11222333000182");     // false
```

**O que a validação faz**
- **Formatos:** aceita o CNPJ numérico e o alfanumérico, adotado pela Receita em julho de 2026. Os dois dígitos verificadores são sempre numéricos.
- **Máscara:** deve estar completa ou ausente. Máscaras parciais ou fora de posição são rejeitadas.
- **Entradas inválidas:** retorna `false`, sem lançar exceção, para `null`, texto vazio, tamanho errado, espaços e dígitos Unicode.
- **CNPJ zerado:** `00000000000000` é rejeitado explicitamente, pois seus dígitos verificadores conferem. As outras sequências repetidas já falham no cálculo.
- **Limite:** não verifica se o CNPJ está cadastrado na Receita.

**Letras minúsculas:** são rejeitadas. Se a entrada vier de digitação do usuário, chame `toUpperCase(Locale.ROOT)` antes de validar.

O pacote `br.com.exemplo` é provisório; troque-o pelo do seu projeto.

**Arquivos**
- `pom.xml`
- `src/main/java/br/com/exemplo/ValidadorCnpj.java`
- `src/test/java/br/com/exemplo/ValidadorCnpjTest.java`
