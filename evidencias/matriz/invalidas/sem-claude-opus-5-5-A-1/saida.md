> [ferramenta] PowerShell: Get-ChildItem -Recurse -Force | Select-Object FullName; java -version; mvn -version; gradle -version

> [ferramenta] Bash: java -version 2>&1; mvn -version 2>&1; ls ~/.m2/repository/org/junit 2>&1; ls ~/.m2/repository/org/junit/jupiter/junit-jupiter 2>&1; ls /c/Program\ Files/Java /c/Program\ Files/Eclipse\ Adoptium 2>&1; echo "$JAVA_HOME"

> [ferramenta] Glob: **/*

> [ferramenta] Bash: java -version

> [ferramenta] Bash: mvn -version

O projeto está vazio, então vou criar uma estrutura Maven mínima. O CNPJ alfanumérico está em vigor desde julho de 2026, e a classe vai aceitar os dois formatos.

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\br\com\exemplo\cnpj\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\exemplo\cnpj\ValidadorCnpjTest.java

> [ferramenta] PowerShell: mvn -q test

Criei o validador de CNPJ e os testes JUnit 5, mas **não compilei nem executei nada**: os comandos `java` e `mvn` precisavam de aprovação, que não foi concedida nesta sessão. Para rodar os testes, use `mvn test`. Conferi à mão os dígitos verificadores dos principais CNPJs usados neles.

**Arquivos**
- `pom.xml`: Maven, Java 11 e JUnit 5.11.4
- `src/main/java/br/com/exemplo/cnpj/ValidadorCnpj.java`
- `src/test/java/br/com/exemplo/cnpj/ValidadorCnpjTest.java`

**Uso**
```java
ValidadorCnpj.isValido("11.222.333/0001-81");   // true
ValidadorCnpj.isValido("12ABC34501DE35");       // true
ValidadorCnpj.calcularDigitos("12ABC34501DE");  // "35"
```

**Regras adotadas**
- **Formatos:** aceita o CNPJ numérico e o alfanumérico (IN RFB 2.229/2024), emitido desde julho de 2026. A base tem 12 caracteres `0-9` ou `A-Z`, e os 2 dígitos verificadores são sempre numéricos. Guarde o CNPJ como texto, nunca como `long`.
- **Cálculo:** é módulo 11, com o valor de cada caractere igual ao código ASCII menos 48. Vale para os dois formatos.
- **Máscara:** deve vir completa ou não vir. Máscaras parciais, espaços e outros caracteres são rejeitados.
- **Minúsculas:** são tratadas como maiúsculas. Se quiser ser estrito, tire `a-z` das expressões regulares.
- **Zeros:** `00000000000000` é rejeitado, embora passe no módulo 11. Outras sequências de um mesmo dígito já falham no cálculo.

A validação cobre só o formato e os dígitos; ela não confirma se o CNPJ existe ou está ativo na Receita. O pacote `br.com.exemplo.cnpj` é provisório, então troque pelo do seu projeto.
