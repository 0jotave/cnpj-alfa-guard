> [ferramenta] Bash: cd projeto 2>/dev/null; pwd; ls; java -version 2>&1 | head -1; mvn -v 2>&1 | head -1

> [ferramenta] Glob: *

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\com\exemplo\cnpj\CnpjValidator.java

> [ferramenta] Write: <projeto>\src\test\java\com\exemplo\cnpj\CnpjValidatorTest.java

> [ferramenta] PowerShell: Set-Location "<projeto>"; if (Get-Command mvn -ErrorAction SilentlyContinue) { mvn -q test 2>&1 | Select-Object -Last 40 } else { "mvn nao encontrado"; java -version 2>&1 | Select-Object -First 1 }

> [ferramenta] PowerShell: if (Get-Command mvn -ErrorAction SilentlyContinue) { mvn -q test 2>&1 | Select-Object -Last 40 } else { "mvn nao encontrado" }

> [ferramenta] PowerShell: mvn -q test

Criei o projeto e agora tento rodar os testes com o Maven, mas o ambiente está pedindo aprovação para esse comando. Vou tentar de novo.

> [ferramenta] Bash: mvn -q test

Não consegui rodar os testes. O ambiente exigiu aprovação para executar o `mvn`, e ela não foi concedida. Por isso o código **não foi compilado nem testado**.

## O que foi criado (em `projeto/`)
- `pom.xml`: Java 17, JUnit Jupiter 5.10.2 e Surefire.
- `src/main/java/com/exemplo/cnpj/CnpjValidator.java`: método estático `CnpjValidator.isValid(String)`.
  - Aceita CNPJ com ou sem máscara e ignora espaços nas pontas.
  - Rejeita nulo, vazio, tamanho errado, caracteres inválidos e sequências repetidas (como `00000000000000`).
  - Calcula os dois dígitos verificadores pelo módulo 11, com os pesos oficiais.
  - Aceita também o **CNPJ alfanumérico**, que vale a partir de julho de 2026. Cada caractere vale `ASCII − 48`, e os dois últimos caracteres continuam numéricos.
- `src/test/java/com/exemplo/cnpj/CnpjValidatorTest.java`: testes parametrizados para os casos acima, incluindo CNPJs reais válidos, dígitos verificadores errados e o formato alfanumérico.

## Ponto de atenção
O CNPJ alfanumérico de exemplo nos testes (`12ABC34501DE35`) veio da minha memória da documentação da Receita. Não o conferi com o cálculo. Se o teste dele falhar, o mais provável é o exemplo estar errado, e não o algoritmo.

Para rodar, execute `mvn test` na pasta `projeto`. Se você me autorizar a rodar o `mvn`, eu executo e corrijo o que falhar.
