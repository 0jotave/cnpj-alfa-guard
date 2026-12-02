> [ferramenta] Skill: cnpj-alfanumerico

> [ferramenta] Bash: cd "<projeto>"; S=.claude/skills/cnpj-alfanumerico; cat $S/referencias/CnpjAlfanumerico.java $S/referencias/REGRAS.md; find . -type f -not -path './.claude/*' | head -50; java -version; mvn -v; gradle -v; find ~/.m2 -name '*junit*.jar' | head

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\CnpjAlfanumerico.java

> [ferramenta] Read: <projeto>\.claude\skills\cnpj-alfanumerico\referencias\REGRAS.md

> [ferramenta] Glob: **/*.{java,xml,gradle,kts,jar}

> [ferramenta] Bash: java -version; javac -version; mvn -v; gradle -v

O projeto está vazio, então vou montar uma estrutura Maven com JUnit 5. O algoritmo vem da referência da skill, porque desde julho de 2026 o CNPJ também pode ter letras.

> [ferramenta] Write: <projeto>\src\main\java\br\com\cnpj\CnpjAlfanumerico.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\cnpj\CnpjAlfanumericoTest.java

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Bash: mvn -q test

Criei a classe que valida CNPJ numérico e alfanumérico, com testes JUnit 5. **Não compilei nem executei nada:** os comandos para checar Java e Maven e para rodar `mvn test` exigiam aprovação e foram barrados.

Arquivos:
- `src/main/java/br/com/cnpj/CnpjAlfanumerico.java`
- `src/test/java/br/com/cnpj/CnpjAlfanumericoTest.java`
- `pom.xml` (Java 17 e JUnit 5)

Para rodar os testes, na pasta do projeto:

```
mvn test
```

**Letras no CNPJ:** desde 31/07/2026 a Receita emite CNPJs com letras, como `12.ABC.345/01DE-35`, e os numéricos continuam válidos. A classe aceita os dois. O cálculo foi copiado da implementação de referência da skill `cnpj-alfanumerico` do projeto, mudando só o pacote.

Métodos disponíveis:

| Método | O que faz |
|---|---|
| `isValido` | Valida o formato e os dígitos verificadores, com ou sem máscara |
| `normalizar` | Remove a máscara e os espaços nas pontas e converte para maiúsculas |
| `formatar` | Aplica a máscara, sem conferir os dígitos verificadores |
| `calcularDv` | Calcula os dois dígitos a partir das 12 primeiras posições |

`isValido` **recusa letras minúsculas**. Para entrada digitada por usuário, normalize antes:

```java
boolean ok = CnpjAlfanumerico.isValido(CnpjAlfanumerico.normalizar(entrada));
```

Se for guardar o CNPJ em banco ou trafegar em JSON, trate-o como texto (`CHAR(14)` ou `String`), nunca como número.
