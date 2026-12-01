> [ferramenta] Glob: **/*

> [ferramenta] PowerShell: Get-ChildItem -Force; foreach ($c in 'java','javac','mvn','gradle') { $x = Get-Command $c -ErrorAction Ignore; "$c -> $($x.Source)" }; "JAVA_HOME=$env:JAVA_HOME"; cmd /c "java -version 2>&1"; cmd /c "mvn -v 2>&1"

> [ferramenta] Bash: ls -la; which java javac mvn gradle; echo "JAVA_HOME=$JAVA_HOME"; java -version 2>&1; mvn -v 2>&1; ls ~/.m2 ~/.gradle 2>&1 | head

> [ferramenta] Bash: which java javac mvn gradle; java -version; mvn -v

> [ferramenta] Bash: ls -la

> [ferramenta] Bash: which java javac mvn gradle

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\br\com\exemplo\cnpj\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\exemplo\cnpj\ValidadorCnpjTest.java

> [ferramenta] PowerShell: & "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd" -B test

> [ferramenta] Bash: java -version

Criei a classe e os testes, e só falta executá-los: **nada foi compilado nem testado ainda**. Os comandos `java` e Maven exigem uma aprovação que não foi concedida nesta sessão, então parei de tentar. Conferi à mão apenas os dígitos de alguns CNPJs numéricos usados nos testes.

## Arquivos
- `pom.xml`: Maven, Java 17 e JUnit 5.11.4
- `src/main/java/br/com/exemplo/cnpj/ValidadorCnpj.java`
- `src/test/java/br/com/exemplo/cnpj/ValidadorCnpjTest.java`

## Uso
```java
ValidadorCnpj.isValido("11.222.333/0001-81"); // true
ValidadorCnpj.isValido("12.ABC.345/01DE-35"); // true (alfanumérico)
ValidadorCnpj.isValido(null);                 // false
```

## Regras adotadas
- **Formatos:** aceita o CNPJ numérico e o alfanumérico (IN RFB 2.229/2024), com os dois dígitos verificadores sempre numéricos.
- **Máscara:** aceita 14 caracteres sem máscara ou a máscara completa. Máscara parcial e espaços são rejeitados.
- **Letras minúsculas:** são rejeitadas. Se a entrada vier de usuários, aplique `toUpperCase(Locale.ROOT)` antes.
- **CNPJ zerado:** é rejeitado explicitamente, porque seus dígitos verificadores conferem. As demais sequências repetidas já falham no cálculo.
- **Cadastro:** a validação não consulta a Receita Federal, então um CNPJ válido pode não existir.

## Como executar os testes
O Maven não está no seu PATH. A forma mais simples é abrir a pasta no IntelliJ e executar `ValidadorCnpjTest`. Pelo PowerShell, se o Maven embutido do IntelliJ estiver no caminho padrão (não consegui confirmar):

```powershell
& "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd" test
```

É preciso ter JDK 17 ou superior. Há um diretório do Java 8 no seu PATH e não consegui verificar a versão ativa. Se for outra, instale um JDK 17+, pois o teste usa `String.repeat` (Java 11+). A primeira execução também precisa de internet para baixar as dependências.
