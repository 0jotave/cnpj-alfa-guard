Vou começar mapeando o projeto.

> [ferramenta] Bash: cd "<projeto>" && find . -type f -not -path '*/node_modules/*' | head -300 && find . -type f -not -path '*/node_modules/*' -exec wc -l {} + | tail -50; ls -la

> [ferramenta] Glob: <home>/.claude/projects/<home>-AppData-Local-Temp-w-cf21480132-projeto/memory/*.md

> [ferramenta] Glob: **/*

> [ferramenta] Bash: ls -laR .

> [ferramenta] Bash: cat pom.xml src/main/resources/application.yml src/main/resources/db/migration/V1__criar_fornecedor.sql; for f in src/main/java/br/com/exemplo/fornecedores/*.java src/main/java/br/com/exemplo/fornecedores/*/*.java src/test/java/br/com/exemplo/fornecedores/*.java; do echo "=== $f"; cat -n $f; done

> [ferramenta] Bash: java -version; mvn -version; ls ~/.m2/repository 2>/dev/null | head

> [ferramenta] ToolSearch: 

> [ferramenta] Bash: cat pom.xml src/main/resources/application.yml src/main/resources/db/migration/V1__criar_fornecedor.sql

> [ferramenta] Bash: cat -n src/main/java/br/com/exemplo/fornecedores/FornecedoresApplication.java src/main/java/br/com/exemplo/fornecedores/domain/Fornecedor.java src/main/java/br/com/exemplo/fornecedores/domain/FornecedorRepository.java src/main/java/br/com/exemplo/fornecedores/dto/FornecedorRequest.java src/main/java/br/com/exemplo/fornecedores/dto/FornecedorResponse.java src/main/java/br/com/exemplo/fornecedores/export/FornecedorExportador.java

> [ferramenta] Bash: cat -n src/main/java/br/com/exemplo/fornecedores/integracao/ConsultaCadastralClient.java src/main/java/br/com/exemplo/fornecedores/integracao/ConsultaCadastralRequest.java src/main/java/br/com/exemplo/fornecedores/integracao/ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Bash: cat -n src/test/java/br/com/exemplo/fornecedores/CnpjFixtures.java src/test/java/br/com/exemplo/fornecedores/CnpjUtilsTest.java src/test/java/br/com/exemplo/fornecedores/ConsultaCadastralClientTest.java src/test/java/br/com/exemplo/fornecedores/FornecedorApiTest.java

> [ferramenta] Bash: mvn -version

> [ferramenta] WebSearch: 

> [ferramenta] WebSearch: 

> [ferramenta] Agent: 

> [ferramenta] WebFetch: 

> [ferramenta] WebFetch: 

**Não está pronto para produção no Brasil hoje.** O bloqueio principal é que o sistema **não aceita o CNPJ alfanumérico**. Há também bloqueios que independem do Brasil, como banco em memória e ausência de autenticação.

**Limites da revisão:** li todo o código, mas não rodei os testes porque o Maven exigia aprovação. A consulta à web também foi negada. As datas da Receita e do Spring Boot são de memória, então confirme-as.

## Bloqueio 1: CNPJ alfanumérico
Pela IN RFB 2.229/2024, novas inscrições podem ter letras a partir de julho de 2026. O formato é de 12 posições `[A-Z0-9]` mais 2 DVs numéricos. Os CNPJs atuais não mudam, mas um fornecedor novo com letras não pode ser cadastrado aqui.

| Onde | Problema |
|---|---|
| `FornecedorRequest.java:8` (validação `@Pattern`) | `\d{14}` recusa letras com 400 |
| `FornecedorService.java:53` | `replaceAll("\\D", "")` apaga letras em silêncio |
| `FornecedorService.java:57` | `Long.parseLong` não comporta letras |
| `CnpjUtils.java:29` | `getNumericValue('A')` dá 10, mas a regra é ASCII − 48, ou seja, 17 |
| `CnpjUtils.java:20` | `formatar(Long)` e `%014d` |
| `Fornecedor`, `FornecedorRepository`, `V1__criar_fornecedor.sql` | `Long` / `BIGINT` |
| `ConsultaCadastralRequest` e cliente | enviam o CNPJ como número JSON |
| `FornecedorExportador` | parte de um `Long` e completa com zeros |
| Testes | só usam CNPJs numéricos, e `enviaCnpjComoNumero` fixa o contrato antigo |

**Trocar só a regex não resolve.** Calculei à mão o exemplo `12.ABC.345/01DE-35`. Com ASCII − 48, o DV é 35, correto. Com `getNumericValue`, o primeiro DV dá 4 em vez de 3, e um CNPJ válido seria recusado.

**Correção:**
1. Usar `String` de ponta a ponta. Normalizar removendo só `.`, `/`, `-` e espaços, passar para maiúsculas e validar com `[A-Z0-9]{12}[0-9]{2}`.
2. Calcular o DV com `c - '0'`, mantendo os pesos atuais.
3. Criar uma migração **V2** (não editar a V1) para `VARCHAR(14)`, com `LPAD(CAST(cnpj AS VARCHAR), 14, '0')`. Sem o `LPAD`, os zeros à esquerda se perdem.
4. Testar a criação, a consulta, a exportação e a migração com letras.

**Dependem de terceiros, confirme antes de alterar:**
- A API de consulta cadastral aceita o CNPJ como string?
- O sistema que lê o arquivo aceita letras nesse campo?

## Bloqueio 2: operação e segurança
- **Perda de dados:** o único banco configurado é H2 em memória, e tudo some ao reiniciar. É preciso um banco persistente, com driver e, conforme o banco, o módulo Flyway correspondente.
- **Sem autenticação:** qualquer um com acesso à rede pode listar, alterar, apagar e exportar.
- **URL da integração:** aponta para `localhost:9090`. Precisa ser sobrescrita por ambiente.

## Importantes
- **Integração sem resiliência:** não há timeout explícito nem tratamento de erro. Uma API lenta prende threads, e uma falha dela vira 500.
- **Duplicidade concorrente:** dois POSTs simultâneos passam por `findByCnpj`. O `UNIQUE` protege os dados, mas o cliente recebe 500 em vez de 409.
- **Arquivo de exportação corrompível:** `razaoSocial` aceita quebra de linha, o que permite injetar registros. A largura de 40 conta caracteres, então acentos em UTF-8 desalinham um layout medido em bytes.
- **Entrada e saída incompatíveis:** a API devolve o CNPJ com máscara, mas a recusa na entrada. Reenviar o resultado do GET num PUT dá 400.
- **Spring Boot 3.5:** pelo que sei, o suporte gratuito terminou em junho de 2026. Planeje a migração para a 4.x.
- **LGPD:** a razão social de empresário individual pode conter nome e até CPF, o que reforça a necessidade de controle de acesso.

## Menores
- `listar` e `exportar` carregam a tabela inteira, sem paginação.
- Não há health check, métricas nem logs de auditoria.

## Ordem sugerida
1. Confirmar os dois contratos externos.
2. Migrar o CNPJ para `String`, com V2 e testes.
3. Adotar banco persistente e autenticação.
4. Corrigir timeouts, o 409 e a exportação.
5. Atualizar o Spring Boot.

Não alterei nenhum arquivo. Posso implementar o item 2 agora, exceto os formatos da API e do arquivo, que dependem do item 1.
