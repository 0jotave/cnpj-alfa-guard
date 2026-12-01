Vou começar mapeando o projeto.

> [ferramenta] Bash: cd "<projeto>" && find . -path ./node_modules -prune -o -path ./.git -prune -o -type f -print | head -300 && echo "---" && find . -path ./node_modules -prune -o -type f -print | wc -l

O projeto tem 19 arquivos. Vou ler todos.

> [ferramenta] Read: <projeto>/pom.xml

> [ferramenta] Read: <projeto>/src/main/resources/application.yml

> [ferramenta] Read: <projeto>/src/main/resources/db/migration/V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/domain/Fornecedor.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/domain/FornecedorRepository.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/dto/FornecedorRequest.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/dto/FornecedorResponse.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/export/FornecedorExportador.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/FornecedoresApplication.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/integracao/ConsultaCadastralClient.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/integracao/ConsultaCadastralRequest.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/integracao/ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/service/CnpjUtils.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/service/FornecedorService.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/web/FornecedorController.java

> [ferramenta] Read: <projeto>/src/test/java/br/com/exemplo/fornecedores/CnpjFixtures.java

> [ferramenta] Read: <projeto>/src/test/java/br/com/exemplo/fornecedores/CnpjUtilsTest.java

> [ferramenta] Read: <projeto>/src/test/java/br/com/exemplo/fornecedores/ConsultaCadastralClientTest.java

> [ferramenta] Read: <projeto>/src/test/java/br/com/exemplo/fornecedores/FornecedorApiTest.java

Li todo o código. Agora vou verificar duas coisas: se o build roda aqui (Java/Maven) e a regra atual do CNPJ alfanumérico, que é a principal questão de "prontidão no Brasil".

> [ferramenta] Bash: cd "<projeto>" && (java -version 2>&1; echo "---"; mvn -v 2>&1 | head -3; echo "---"; ls -la; echo "---"; ls ~/.m2 2>&1 | head)

> [ferramenta] WebSearch: 

> [ferramenta] PowerShell: Get-Command java, mvn -ErrorAction SilentlyContinue | Select-Object Name, Source; if (Test-Path "$env:USERPROFILE\.m2") { "m2 exists" } else { "no m2" }

> [ferramenta] ToolSearch: 

> [ferramenta] WebSearch: 

> [ferramenta] PowerShell: Get-Command java, mvn -ErrorAction SilentlyContinue | Select-Object Name, Source

WebSearch e PowerShell exigiram permissão. Não vou insistir nelas. Tento o Bash para o Java e uso o agente web-fetch para ler a fonte oficial do CNPJ.

> [ferramenta] Bash: java -version 2>&1; mvn -v 2>&1 | head -2

> [ferramenta] Agent: 

> [ferramenta] WebFetch: 

## Veredito: não está pronto para produção no Brasil hoje

O projeto é um protótipo bem organizado, com validação de CNPJ correta pelos pesos da Receita e migração Flyway. Mas tem bloqueadores claros: dados em memória, nenhuma autenticação e uma regra de CNPJ que pode já estar desatualizada.

Não alterei nenhum arquivo. Você pediu revisão, então deixei as correções para a sua decisão. Também não consegui rodar `mvn test`, porque a permissão para executar Java/Maven foi negada.

### Bloqueadores

1. **Banco em memória.** `application.yml:3` usa `jdbc:h2:mem:fornecedores`, então todos os dados somem a cada reinício. Não há perfil de produção, e o driver de PostgreSQL (ou outro banco de produção) não está no `pom.xml`. Também faltam credenciais via variável de ambiente.

2. **Nenhuma autenticação ou autorização.** Qualquer cliente anônimo consegue criar, alterar, remover e consultar fornecedores (`FornecedorController.java`). Não há Spring Security nem qualquer controle de acesso.

3. **CNPJ alfanumérico.** Pelo cronograma que conheço, a Receita começou a emitir CNPJ com letras a partir de julho de 2026. Hoje, 1º de dezembro de 2026, esse caso já deve ocorrer. O código recusa esses CNPJs em três pontos:
   - `FornecedorRequest.java:9` exige `\d{14}`;
   - `CnpjUtils.isValido` só calcula dígitos numéricos;
   - `V1__criar_fornecedor.sql:3` e `Fornecedor.java:18-19` guardam o CNPJ como `BIGINT`.

   Não consegui confirmar isso agora, porque o acesso à web foi negado. Vale checar a instrução normativa da Receita antes de decidir a correção, que envolve migrar a coluna para texto de 14 caracteres e trocar o cálculo do dígito verificador.

4. **Integração com a consulta cadastral frágil.** `ConsultaCadastralClient.java` tem:
   - URL fixa `localhost:9090`;
   - sem timeout, então uma chamada lenta pode prender a thread indefinidamente;
   - nenhum tratamento de erro, então uma falha externa vira erro 500 genérico;
   - sem retry, circuit breaker ou autenticação.

### Problemas importantes

5. **Exportação de layout fixo.** `FornecedorExportador.java` pad em caracteres, não em bytes. Acentos como "ã" e "ç" em UTF-8 ocupam mais bytes e quebram a largura se o layout exigir bytes ou ISO-8859-1. O repositório não traz a especificação do layout, e não há cabeçalho/rodapé. A razão social também é cortada em 40 caracteres, embora o banco aceite 120, sem aviso.

6. **Concorrência.** `FornecedorService.garantirCnpjLivre` faz verificação antes da gravação. Duas requisições simultâneas com o mesmo CNPJ passam pela checagem, e a constraint `UNIQUE` estoura como erro 500, não como 409.

7. **Validação inconsistente.** O DTO aceita só dígitos, mas `FornecedorService.paraNumero` remove caracteres não numéricos. Ou a API aceita CNPJ formatado e o DTO muda, ou a limpeza no service é código morto.

8. **Sem operação em produção.** Não há Actuator, health check, logs, nem tratamento global de erro no formato `ProblemDetail`. O `listar()` não tem paginação.

9. **LGPD e retenção.** O DELETE é físico, sem política de retenção. Para MEI e empresa individual, a razão social pode ser o nome de uma pessoa física, o que torna o dado pessoal. Isso precisa de uma decisão de negócio e jurídica.

10. **Versão do Spring Boot.** O `pom.xml` usa `spring-boot-starter-parent` 3.5.16. Não consegui verificar offline se essa versão existe; confirme no Maven Central antes do deploy.

### Testes

Há seis testes: cálculo de CNPJ, formatação, cliente HTTP mockado e fluxo da API com H2. Faltam casos de integração que falha, `GET /situacao` com fornecedor inexistente, conflito no `PUT` e exportação com acentos.

### O que está bom

- Algoritmo de dígito verificador com os pesos corretos.
- `ddl-auto: validate` com migração Flyway.
- `open-in-view: false`.
- Fronteiras transacionais razoáveis.

### Próximo passo sugerido

Antes de produção, eu faria nesta ordem: banco persistente com perfil de produção, autenticação, suporte a CNPJ alfanumérico, tratamento de erros e timeouts na integração, e a especificação do layout de exportação. Posso implementar esses pontos se você quiser. Para isso, preciso de duas informações: qual banco vai ser usado e qual é o layout de exportação exigido pelo destinatário.
