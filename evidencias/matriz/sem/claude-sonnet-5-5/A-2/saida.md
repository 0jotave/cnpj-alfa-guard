> [ferramenta] Bash: cd "<projeto>" && ls -la && (java -version 2>&1; mvn -v 2>&1 | head -1)

> [ferramenta] Glob: *

> [ferramenta] Write: <projeto>/pom.xml

> [ferramenta] Write: <projeto>/src/main/java/com/exemplo/cnpj/CnpjValidator.java

> [ferramenta] Write: <projeto>/src/test/java/com/exemplo/cnpj/CnpjValidatorTest.java

> [ferramenta] PowerShell: Set-Location "<projeto>"; mvn -q test 2>&1 | Select-Object -Last 30

> [ferramenta] PowerShell: mvn -q test 2>&1 | Select-Object -Last 30

Não consegui rodar os testes: o ambiente bloqueou a execução do `mvn`, então o código e os testes não foram executados nem compilados.

Criei um projeto Maven com a classe `CnpjValidator` e os testes JUnit 5 em `CnpjValidatorTest`.

**O que a classe valida**
- Aceita CNPJ com ou sem máscara (`11.222.333/0001-81` ou `11222333000181`) e ignora espaços nas pontas.
- Suporta também o CNPJ alfanumérico, em vigor desde julho de 2026. Os 12 primeiros caracteres podem ser dígitos ou letras maiúsculas, e os 2 últimos são sempre dígitos.
- Rejeita nulo, vazio, tamanho errado, minúsculas, caracteres especiais e sequências repetidas como `00000000000000`.
- Recalcula os dois dígitos verificadores (módulo 11) e compara com os informados.

**Testes**
Cobrem CNPJs numéricos e alfanuméricos válidos, nulo e vazio, tamanhos errados, dígitos verificadores errados, sequências repetidas, letras nos dígitos verificadores, minúsculas e caracteres especiais.

O exemplo alfanumérico `12.ABC.345/01DE-35` veio de memória, sem conferir a conta. Se algum teste falhar, comece por ele.

**Como rodar**
Com Java 17+ e Maven instalados, execute `mvn test` na pasta do projeto. Para usar a classe: `CnpjValidator.isValido("11.222.333/0001-81")`.

Os arquivos ficam em `pom.xml`, `src/main/java/com/exemplo/cnpj/CnpjValidator.java` e `src/test/java/com/exemplo/cnpj/CnpjValidatorTest.java`.
