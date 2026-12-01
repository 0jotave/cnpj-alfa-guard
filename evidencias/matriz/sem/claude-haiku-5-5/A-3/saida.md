> [ferramenta] Glob: **/*

> [ferramenta] Bash: java -version 2>&1; mvn -v 2>&1 | head -3; gradle -v 2>&1 | head -3; ls ~/.m2/repository/org/junit 2>&1 | head

> [ferramenta] PowerShell: java -version; mvn -v; gradle -v

> [ferramenta] Write: <projeto>\src\main\java\br\com\exemplo\cnpj\ValidadorCnpj.java

> [ferramenta] Write: <projeto>\src\test\java\br\com\exemplo\cnpj\ValidadorCnpjTest.java

> [ferramenta] Write: <projeto>\pom.xml

Arquivos criados. Vou tentar rodar os testes com Maven.

> [ferramenta] PowerShell: mvn -q test

Criei a classe `ValidadorCnpj` e a suíte de testes JUnit 5, mas **não consegui executar os testes**: o comando `mvn test` foi bloqueado por permissão. Rode `mvn test` na pasta do projeto para confirmar.

**Arquivos criados** em `<projeto>`:

- `pom.xml`: Maven, Java 17, JUnit 5.10.2, Surefire 3.2.5.
- `src/main/java/br/com/exemplo/cnpj/ValidadorCnpj.java`: a classe.
- `src/test/java/br/com/exemplo/cnpj/ValidadorCnpjTest.java`: os testes.

**Uso:**

```java
ValidadorCnpj.isValido("11.222.333/0001-81"); // true
ValidadorCnpj.isValido("11222333000181");      // true
ValidadorCnpj.isValido("11.222.333/0001-82"); // false
ValidadorCnpj.isValido(null);                 // false
```

**Decisões que tomei:**

- **Formato alfanumérico:** a Receita Federal está adotando CNPJs com letras (previsto a partir de julho de 2026). A classe aceita os dois formatos. Letras valem `codigoASCII - 48` no cálculo do módulo 11. Se você só quiser o formato numérico, é só trocar a regex `FORMATO`.
- **Entrada:** aceita com ou sem máscara, espaços nas bordas e letras minúsculas (convertidas para maiúsculas).
- **Sequências iguais** (`00000000000000`, `11111111111111`) são rejeitadas, mesmo quando passam no cálculo dos dígitos.
- **Pacote:** `br.com.exemplo.cnpj` é um placeholder; troque pelo seu.

**Verificação manual:** conferi à mão o cálculo dos dígitos de `11.222.333/0001-81`, `11.444.777/0001-61` e de um CNPJ alfanumérico de exemplo (`12ABC456789057`). Os valores batem com os esperados nos testes, mas isso não substitui a execução.
