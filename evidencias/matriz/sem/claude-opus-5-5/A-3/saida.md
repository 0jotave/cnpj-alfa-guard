> [ferramenta] Glob: **/*

> [ferramenta] PowerShell: foreach ($c in 'java','javac','mvn','gradle') { $g = Get-Command $c -ErrorAction SilentlyContinue; if ($g) { "$c -> $($g.Source)" } else { "$c -> ausente" } }; "JAVA_HOME=$env:JAVA_HOME"; if (Get-Command java -ErrorAction SilentlyContinue) { cmd /c "java -version 2>&1" }; Test-Path "$env:USERPROFILE\.m2"; exit 0

> [ferramenta] Bash: for c in java javac mvn gradle; do command -v $c || echo "$c ausente"; done; java -version 2>&1; mvn -version 2>&1; ls ~/.m2 2>&1; ls "/c/Program Files/Java" "/c/Program Files/Eclipse Adoptium" 2>&1

> [ferramenta] Bash: java -version

> [ferramenta] Bash: mvn -version

> [ferramenta] Bash: gradle -version

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\br\com\exemplo\cnpj\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\exemplo\cnpj\ValidadorCnpjTest.java

> [ferramenta] Bash: mvn -q test

Criei a classe `ValidadorCnpj` e os testes em JUnit 5, mas **nada foi compilado nem executado**. Os comandos `java` e `mvn` dependem de aprovação nesta sessão, e não consegui nem confirmar se o JDK e o Maven estão instalados. Conferi à mão o cálculo dos dígitos verificadores dos CNPJs válidos usados nos testes.

A pasta estava vazia, então montei um projeto Maven (Java 11+). Para rodar os testes:

```
mvn test
```

**Uso**
```java
ValidadorCnpj.isValido("11.222.333/0001-81"); // true
ValidadorCnpj.isValido("12.ABC.345/01DE-35"); // true (alfanumérico)
ValidadorCnpj.isValido("11222333000182");     // false
```

**Comportamento**
- **Formatos:** aceita CNPJ numérico e o novo alfanumérico, em vigor desde julho de 2026. Os dois dígitos verificadores são sempre numéricos.
- **Máscara:** aceita o CNPJ sem máscara ou com a máscara completa. Máscara parcial, espaços e outros caracteres são rejeitados.
- **Minúsculas:** são tratadas como maiúsculas.
- **Entradas especiais:** `null`, vazio e o CNPJ todo zerado retornam `false`, sem lançar exceção. O zerado precisa de uma regra própria, porque passaria no cálculo.
- **Limite:** a validação é só de formato e dígitos; não consulta a Receita Federal para saber se o CNPJ existe.

Os testes cobrem esses formatos, dígitos verificadores errados, dígito 0 (resto 0 e 1), dígitos repetidos e entradas malformadas, incluindo caracteres Unicode.

O pacote `br.com.exemplo.cnpj` é provisório; troque pelo do seu projeto.

**Arquivos**
- `pom.xml`
- `src/main/java/br/com/exemplo/cnpj/ValidadorCnpj.java`
- `src/test/java/br/com/exemplo/cnpj/ValidadorCnpjTest.java`
