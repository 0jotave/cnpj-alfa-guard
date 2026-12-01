> [ferramenta] Bash: find . -type f -not -path '*/node_modules/*' | head -200 | xargs wc -c

> [ferramenta] Glob: **/*

> [ferramenta] Bash: ls -laR .

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Grep: ^

> [ferramenta] Bash: mvn -v

> [ferramenta] ToolSearch: 

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\FornecedorRepository.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralClient.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjFixtures.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjUtilsTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\ConsultaCadastralClientTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] WebSearch: 

> [ferramenta] WebSearch: 

> [ferramenta] Bash: mvn -B test

Ainda estou na revisão: já li o código todo e tentei rodar os testes e consultar a web, mas as duas permissões foram negadas. Fecho então com a leitura estática.

## Veredito: não está pronto para produção

O impeditivo específico do Brasil é que **o sistema não aceita o CNPJ alfanumérico**, previsto pela IN RFB 2.229/2024 para novas inscrições a partir de julho de 2026. Fornecedores com o novo formato seriam recusados com 400. Os CNPJs numéricos existentes continuam válidos.

## Bloqueadores

**1. CNPJ tratado como número em todas as camadas**

No novo formato, as 12 primeiras posições aceitam `A-Z0-9` e os 2 DVs continuam numéricos.

| Onde | Problema | Correção |
|---|---|---|
| `FornecedorRequest.java:9` | `\d{14}` recusa letras | `[A-Z0-9]{12}\d{2}`, após normalizar para maiúsculas |
| `FornecedorService.java:53,57` | `\D` apaga letras e `parseLong` não as suporta | Remover só a máscara e manter `String` |
| `CnpjUtils.java:29` | `getNumericValue('A')` dá 10, mas a regra (ASCII − 48) dá 17 | `charAt(i) - '0'`, com validação prévia do formato |
| `CnpjUtils.java:20` | `formatar(Long)` usa `%014d` | Receber `String` |
| `Fornecedor.java:19`, `FornecedorRepository.java:9` | `Long` | `String` |
| `V1__criar_fornecedor.sql:3` | `BIGINT` | Nova migration V2 para `VARCHAR(14)`, com `LPAD` nos dados; não editar a V1 |
| `ConsultaCadastralRequest.java:3`, `ConsultaCadastralClient.java:18` | JSON envia número | `String`, **após confirmar o contrato com o parceiro** |
| `FornecedorExportador.java:19` | Preenche a partir de `Long` | Gravar a string de 14 caracteres; confirmar que quem lê o arquivo aceita letras |

**Trocar só o regex não resolve:** o `\D` apagaria as letras e o CNPJ continuaria recusado. Os testes também fixam o comportamento antigo: `enviaCnpjComoNumero` exige número no JSON e nenhuma fixture tem letras. Inclua `12ABC34501DE35` (o exemplo da Receita), minúsculas, máscara, DV errado e letra no DV.

**2. Banco em memória** (`application.yml:3`): o H2 perde todos os dados ao reiniciar, usa `sa` sem senha e é o único driver no `pom.xml`. É preciso um banco persistente, credenciais externas e testes de migration nele.

**3. Sem autenticação nem autorização:** não há Spring Security. Se a aplicação estiver acessível sem um gateway que autentique, qualquer um lê, altera, exporta e apaga fornecedores. Razão social de MEI ou empresário individual pode conter dado pessoal (LGPD).

**4. Consulta cadastral não configurada para produção:** a URL é `http://localhost:9090`, sem TLS, credencial ou perfil de produção.

## Importantes

- **Spring Boot 3.5.16** (`pom.xml:9`): pelo que sei, o suporte gratuito da linha 3.5 terminou em junho de 2026. Planeje a 4.x ou suporte comercial.
- **Consulta sem timeout nem tratamento de erro** (`ConsultaCadastralClient.java:19`): um parceiro lento prende threads, e uma falha dele vira 500.
- **Corrida no cadastro** (`FornecedorService.java:60`): duas requisições simultâneas passam pela checagem. O `UNIQUE` protege os dados, mas o cliente recebe 500 em vez de 409.
- **Exportação** (`FornecedorExportador.java:24`): quebra de linha na razão social cria registros falsos. Acentos em UTF-8 desalinham o layout se o leitor contar bytes. O corte em 40 caracteres é silencioso.
- **API assimétrica:** ela devolve o CNPJ com máscara, mas recusa a máscara na entrada. Reenviar num PUT o que veio no GET dá 400.
- **Listagem e exportação sem limite** (`findAll()`).
- **Operação:** não há health check, métricas ou trilha de auditoria.

## O que está bom

O projeto tem camadas claras, Flyway com `ddl-auto: validate`, `open-in-view: false`, unicidade no banco e DV correto para o CNPJ numérico, com zeros à esquerda preservados.

## Ordem sugerida

1. Confirmar com o parceiro da consulta e com quem lê o arquivo o suporte a letras. É a dependência externa.
2. Migrar o CNPJ para `String` de ponta a ponta, com V2 e testes.
3. Banco persistente, segurança e configuração de produção.
4. Timeout, erros, exportação e atualização do Spring Boot.

## O que não verifiquei

- **Build e testes:** o Maven não foi autorizado, então não sei se compila ou se os testes passam.
- **Datas e regras externas:** o cronograma do CNPJ e o fim do suporte do Spring vêm do meu conhecimento. Confirme na Receita e em spring.io. O bloqueio a letras está no código e independe disso.

Posso implementar a migração do CNPJ. Só preciso saber se o parceiro já aceita o campo como string.
