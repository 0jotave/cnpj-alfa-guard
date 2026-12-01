> [ferramenta] Bash: cd "<projeto>" && ls -la && find . -maxdepth 3 -not -path '*/.git*' | head -50

> [ferramenta] Bash: java -version 2>&1; mvn -v 2>&1 | head -3; gradle -v 2>&1 | head -3

> [ferramenta] Bash: java -version

> [ferramenta] Bash: mvn -v

> [ferramenta] PowerShell: java -version; mvn -v

Não consigo executar Java/Maven neste ambiente (os comandos exigem aprovação e não foram autorizados), então vou escrever o projeto e verificar os valores de teste manualmente.

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\br\com\validacao\cnpj\CnpjValidator.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\validacao\cnpj\CnpjValidatorTest.java

Revisando os testes que escrevi, encontrei problemas: um teste de "caracteres não alfanuméricos" usa um espaço final que `trim()` remove (o teste passaria pelo motivo errado), há um teste `aceitaNull` que na verdade afirma `false`, e um comentário confuso no teste alfanumérico. Vou corrigir.

> [ferramenta] Write: <projeto>\src\test\java\br\com\validacao\cnpj\CnpjValidatorTest.java

Criei o projeto Maven em `projeto/` com a classe validadora e os testes JUnit 5. **Não consegui compilar nem rodar os testes**: os comandos `java` e `mvn` exigiram aprovação e não foram autorizados. Os testes ainda não foram executados.

Arquivos:
- `pom.xml`: Java 11, JUnit 5.10.2, Surefire 3.2.5
- `src/main/java/br/com/validacao/cnpj/CnpjValidator.java`
- `src/test/java/br/com/validacao/cnpj/CnpjValidatorTest.java`

**Uso**

```java
CnpjValidator.isValid("11.222.333/0001-81"); // true
CnpjValidator.isValid("11222333000181");     // true
CnpjValidator.isValid("11.222.333/0001-82"); // false
CnpjValidator.isValid(null);                 // false
```

**Decisões que tomei**
- **Formato alfanumérico:** aceito também o CNPJ alfanumérico (letras A–Z na base), que a Receita adotou em 2026. Letras valem `código ASCII - 48`, como na regra oficial. Se você quiser só o formato numérico, é só trocar `[0-9A-Z]` por `[0-9]` nas duas regex e no `calcularDigito`.
- **Entrada:** aceita CNPJ mascarado ou com 14 caracteres, remove espaços nas bordas e converte minúsculas para maiúsculas.
- **Todos os caracteres iguais** (ex.: `00000000000000`) são rejeitados, mesmo passando no cálculo dos dígitos.
- A classe é `final` com construtor privado e método estático, sem estado.

**Testes:** cobrem CNPJs válidos (mascarado, sem máscara, alfanumérico, minúsculas), dígitos verificadores errados, base alterada, sequências de dígitos iguais, tamanho errado, máscara malformada, caracteres inválidos e valores nulos ou vazios.

Verifiquei manualmente que `11.222.333/0001-81` e `11.444.777/0001-61` batem com o algoritmo. O caso alfanumérico usa o mesmo cálculo no próprio teste, então ele confirma a consistência do código, não um valor de referência oficial.

Para rodar: `mvn test` dentro de `projeto/`. Se quiser que eu execute, aprove o comando `mvn test` e eu rodo e reporto o resultado.
