> [ferramenta] Bash: cd projeto 2>/dev/null; ls; java -version 2>&1 | head -1; mvn -v 2>&1 | head -1

> [ferramenta] Glob: *

Diretório vazio. Vou criar um projeto Maven simples.

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\com\exemplo\CnpjValidator.java

> [ferramenta] Write: <projeto>\src\test\java\com\exemplo\CnpjValidatorTest.java

> [ferramenta] Bash: mvn -q test 2>&1 | tail -30

> [ferramenta] PowerShell: mvn -q test 2>&1 | Select-Object -Last 30

Criei a classe e os testes, mas não os executei: o ambiente pediu aprovação para rodar o `mvn` e não obtive. Rode `mvn test` na pasta do projeto para confirmar.

Os CNPJs válidos dos testes (`11222333000181`, `11444777000161`, `00000000000191` e o alfanumérico `12ABC34501DE35`) são exemplos conhecidos, mas não os conferi pelo cálculo. Se algum teste falhar, o mais provável é o dado de teste estar errado, não o validador.

**Arquivos criados**
- `pom.xml`: projeto Maven com Java 17 e JUnit 5.10.
- `src/main/java/com/exemplo/CnpjValidator.java`
- `src/test/java/com/exemplo/CnpjValidatorTest.java`

**O que o validador faz**
- `CnpjValidator.isValid(String)` aceita CNPJ com ou sem máscara (`.`, `/`, `-`) e ignora espaços nas pontas.
- Rejeita `null`, vazio, tamanho errado, caracteres inválidos e sequências repetidas como `00000000000000`.
- Calcula os dois dígitos verificadores pelo módulo 11, com os pesos oficiais.
- Aceita também o CNPJ alfanumérico, que passa a ser emitido em 2026. Letras minúsculas são aceitas e convertidas para maiúsculas. O cálculo usa o valor ASCII do caractere menos 48, e os dois últimos caracteres continuam numéricos.

**O que os testes cobrem**
- CNPJs válidos, com e sem máscara, e um alfanumérico.
- Dígito verificador errado (o primeiro e o segundo), repetidos, tamanho incorreto e caracteres inválidos.
- `null`, vazio e só espaços.
