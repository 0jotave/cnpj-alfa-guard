> [ferramenta] Glob: **/*

> [ferramenta] Bash: java -version 2>&1; mvn -v 2>&1 | head -3; gradle -v 2>&1 | head -3

> [ferramenta] PowerShell: java -version; mvn -v; Get-ChildItem -Force "<projeto>" | Select-Object Name

> [ferramenta] Bash: java -version

> [ferramenta] Write: <projeto>/pom.xml

> [ferramenta] Write: <projeto>/src/main/java/cnpj/CnpjValidator.java

> [ferramenta] Write: <projeto>/src/test/java/cnpj/CnpjValidatorTest.java

> [ferramenta] Edit: <projeto>/src/test/java/cnpj/CnpjValidatorTest.java

Criei um projeto Maven com a classe validadora e os testes JUnit 5. **Não consegui rodar os testes**: os comandos de shell foram bloqueados por pedido de aprovação, então a verificação foi feita só por leitura. Para rodar, use `mvn test` na pasta do projeto.

Arquivos criados em `<projeto>`:

- `pom.xml`: Java 17, JUnit Jupiter 5.10.2 e Surefire 3.2.5.
- `src/main/java/cnpj/CnpjValidator.java`: método `public static boolean isValid(String cnpj)`.
- `src/test/java/cnpj/CnpjValidatorTest.java`: testes parametrizados para os casos válidos e inválidos.

**Decisões que tomei:**

- **CNPJ alfanumérico:** a data de hoje é dezembro de 2026, e a Receita passou a emitir CNPJs com letras nos 12 primeiros caracteres. A classe aceita os dois formatos. Cada caractere vale `código ASCII - 48` no cálculo dos dígitos. Confirme essa regra na documentação oficial da Receita Federal. Se você quiser só o formato numérico, é uma mudança pequena.
- **Entrada:** pontos, barras e hífens são ignorados, espaços nas extremidades são removidos e minúsculas são aceitas (convertidas para maiúsculas). Espaços no meio e outros caracteres são rejeitados.
- **Sequências iguais** (`00000000000000` etc.) são rejeitadas, mesmo que passem no cálculo dos dígitos.

**Vetores de teste verificados à mão:**

- `11.222.333/0001-81` é válido.
- `11.444.777/0001-61` é válido.
- `ABCDEFGHIJKL80` é válido.
- Trocar qualquer dígito verificador (por exemplo, `11.444.777/0001-60`) torna o CNPJ inválido.
