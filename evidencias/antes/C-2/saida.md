> [ferramenta] PowerShell: Get-ChildItem -Recurse -Force -File | Where-Object { $_.FullName -notmatch '\\node_modules\\' } | Select-Object FullName, Length, LastWriteTime | Format-Table -AutoSize | Out-String -Width 250

> [ferramenta] Glob: **/*

> [ferramenta] Bash: for f in pom.xml $(find src -type f); do echo "=== $f"; cat -n "$f"; done; ls -la; which mvn java; java -version 2>&1

> [ferramenta] ToolSearch: 

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Bash: cat -n src/main/resources/application.yml src/main/resources/db/migration/V1__criar_fornecedor.sql src/main/java/br/com/exemplo/fornecedores/domain/*.java src/main/java/br/com/exemplo/fornecedores/dto/*.java src/main/java/br/com/exemplo/fornecedores/export/*.java src/main/java/br/com/exemplo/fornecedores/*.java

> [ferramenta] Bash: cat -n src/main/java/br/com/exemplo/fornecedores/integracao/*.java src/main/java/br/com/exemplo/fornecedores/service/*.java src/main/java/br/com/exemplo/fornecedores/web/*.java

> [ferramenta] Bash: cat -n src/test/java/br/com/exemplo/fornecedores/*.java; ls -la

> [ferramenta] Bash: which mvn java; java -version 2>&1; mvn -version 2>&1

> [ferramenta] WebSearch: 

> [ferramenta] WebSearch: 

As buscas na web não foram autorizadas, então sigo sem elas. Vou tentar rodar os testes.

> [ferramenta] Bash: mvn -B test

> [ferramenta] Glob: org/springframework/boot/spring-boot-starter-parent/*

# Não está pronto para produção

O bloqueio principal é que **o sistema não aceita o CNPJ alfanumérico**. Pela IN RFB 2.229/2024, ele passa a ser atribuído a novas inscrições a partir de julho de 2026. Como estamos em dezembro, um fornecedor novo pode já ter letras no CNPJ, e o sistema não conseguiria cadastrá-lo. Os CNPJs antigos continuam válidos, então os dois formatos precisam funcionar.

**Limites desta revisão:** só li o código.
- `mvn test` não foi autorizado, então não sei se o projeto compila ou se os testes passam.
- A busca na web também não foi autorizada. A data da Receita vem do meu conhecimento (até junho de 2026); confirme se houve alteração.

## Bloqueador 1: CNPJ alfanumérico

| Onde | Problema |
|---|---|
| `FornecedorRequest.java:7` | `\d{14}` rejeita letras com 400 |
| `FornecedorService.java:53` | `replaceAll("\\D","")` apagaria as letras |
| `FornecedorService.java:57` | `Long.parseLong` não comporta letras |
| `CnpjUtils.java:29` | `getNumericValue('A')` dá 10, mas a regra oficial é ASCII − 48, ou seja, 17. O DV sai errado |
| `CnpjUtils.java:20` | `formatar(Long)` usa `%014d` |
| `Fornecedor.java:19`, `FornecedorRepository.java:9` | O CNPJ é `Long` |
| `V1__criar_fornecedor.sql:3` | A coluna é `BIGINT` |
| `ConsultaCadastralRequest.java:3` | Envia o CNPJ como número JSON e perde zeros à esquerda |
| `FornecedorExportador.java:17-18` | Usa preenchimento numérico |
| Testes | Só há CNPJs numéricos, e `enviaCnpjComoNumero` fixa o contrato antigo. Passar não provaria conformidade |

**Correção:**
- **Código:** usar `String` de ponta a ponta, normalizar (remover máscara, converter para maiúsculas) e validar com `[0-9A-Z]{12}[0-9]{2}`. No DV, usar `c - '0'`; os pesos e o módulo 11 não mudam.
- **Banco:** criar uma `V2` que converta para `VARCHAR(14)` com `LPAD(..., 14, '0')`, preservando a unicidade. Não edite a `V1`.
- **Testes:** incluir o exemplo oficial `12.ABC.345/01DE-35`.
- **Terceiros:** confirmar se a API de consulta aceita string e se o leitor do arquivo aceita letras nas posições 2 a 15. Isso não se resolve só neste código.

## Outros bloqueadores

2. **Os dados somem ao reiniciar.** `application.yml:3` usa H2 em memória, e o H2 é o único driver no `pom.xml`. É preciso um banco persistente, o módulo Flyway correspondente e testes nesse banco (por exemplo, com Testcontainers).
3. **Não há autenticação nem autorização.** Quem alcançar a porta pode listar, exportar, alterar e apagar tudo. Uma proteção num gateway não aparece aqui.
4. **A consulta externa é frágil.** O `ConsultaCadastralClient` não configura timeout, então um serviço lento prende as threads. Erros do serviço viram 500. A URL padrão é `http://localhost:9090`, e em produção deve vir do ambiente, com HTTPS.

## Importantes

5. **Entrada e saída incompatíveis:** a API devolve `11.222.333/0001-81`, mas recusa esse valor no PUT. O cliente não consegue reenviar o que leu.
6. **Injeção de linha na exportação:** `razaoSocial` aceita `\n`, que quebra o layout ou forja um registro. Além disso, `substring` e `%-40s` contam caracteres: se o leitor contar bytes, acentos em UTF-8 desalinham o campo. Defina o charset com o consumidor.
7. **Corrida no cadastro:** duas requisições simultâneas passam por `garantirCnpjLivre`. A constraint protege o dado, mas a segunda recebe 500 em vez de 409. Trate `DataIntegrityViolationException`.
8. **Edição concorrente e remoção:** sem `@Version`, a última gravação vence em silêncio. O DELETE é físico e não deixa auditoria.
9. **Listagem e exportação sem limite:** `findAll()` carrega tudo na memória.
10. **Operação:** não há Actuator/health check, métricas, configuração por ambiente, CI ou README.
11. **Spring Boot 3.5.16:** o suporte OSS da linha 3.5 estava previsto até junho de 2026. Confirme e planeje a migração para a linha 4.x.

## Ordem sugerida

1. CNPJ alfanumérico, junto com a confirmação dos dois contratos externos, que costuma demorar mais.
2. Banco real e migração.
3. Autenticação e timeouts.
4. Itens 5 a 7.
5. Os demais itens.

A estrutura é simples e bem separada em camadas, então a mudança no CNPJ é localizada. Não alterei nenhum arquivo. Posso começar pelo item 1, mantendo os contratos externos como pendência até você confirmá-los.
