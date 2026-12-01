> [ferramenta] Glob: **/*

> [ferramenta] PowerShell: Get-ChildItem -Recurse -Force -File | Select-Object FullName,Length,LastWriteTime | Format-Table -AutoSize -Wrap

> [ferramenta] Bash: cd <home>/AppData/Local/Temp/w/b8a1a055fe/projeto; for f in pom.xml $(find src/main -type f); do echo "=== $f"; cat -n "$f"; done

> [ferramenta] Bash: cd <home>/AppData/Local/Temp/w/b8a1a055fe/projeto; for f in $(find src/test -type f); do echo "=== $f"; cat -n "$f"; done; java -version 2>&1; mvn -v 2>&1 | head -5

> [ferramenta] Bash: grep -rn "" pom.xml src/main --include=* -h | head -700

> [ferramenta] Bash: grep -rn "" -h src/test

> [ferramenta] Bash: java -version; mvn -v

> [ferramenta] ToolSearch: 

> [ferramenta] PowerShell: mvn -q -B test "-DbuildDirectory=x"

> [ferramenta] WebSearch: 

> [ferramenta] WebSearch: 

> [ferramenta] PowerShell: mvn -B test

Li todo o código, e a execução dos testes e as buscas na web foram bloqueadas por permissão. Fecho a revisão com o que a leitura já sustenta.

# Veredito: não está pronto para produção

O bloqueador específico do Brasil é que **o sistema não aceita o CNPJ alfanumérico**. A IN RFB 2.229/2024 prevê sua emissão para novas inscrições a partir de julho de 2026. Os CNPJs numéricos existentes continuam válidos, então os dois formatos precisam conviver. Não consegui confirmar online o andamento da emissão até hoje (01/12/2026).

## Bloqueadores

**1. CNPJ só numérico, de ponta a ponta**

O exemplo oficial `12ABC34501DE35` falha em todas as camadas:

| Local | Problema |
|---|---|
| `FornecedorRequest.java:9` | `\d{14}` rejeita letras com 400 |
| `FornecedorService.java:53` | `replaceAll("\\D", "")` apaga as letras |
| `FornecedorService.java:57` | `Long.parseLong` não comporta letras |
| `CnpjUtils.java:29` | `getNumericValue('A')` dá 10, e a regra é ASCII − 48 = 17. Para o exemplo, o DV1 sai 4 em vez de 3 |
| `CnpjUtils.java:20` | `formatar(Long)` usa `%014d` |
| `Fornecedor.java:19`, `FornecedorRepository.java:9` | `Long` |
| `V1__criar_fornecedor.sql:3` | `BIGINT` |
| `FornecedorExportador.java:19-20` | parte de um `Long` e completa com zeros |
| `ConsultaCadastralRequest.java:3`, `ConsultaCadastralClient.java:18` | enviam o CNPJ como número JSON |

Afrouxar só a regex não resolve. A correção é:
- **Tipo:** `String` em todo o fluxo, em maiúsculas, com `[0-9A-Z]{12}[0-9]{2}`.
- **DV:** módulo 11 com `c - '0'`, mantendo os pesos atuais.
- **Banco:** uma nova migration V2 para `VARCHAR(14)`, com `LPAD` de zeros nos registros existentes. Não edite a V1.
- **Contratos externos:** confirme com o provedor da consulta cadastral e com quem lê o arquivo exportado que ambos aceitam letras. Isso não se resolve só neste repositório.

Os testes não detectam o problema: todas as fixtures são numéricas e `enviaCnpjComoNumero` fixa o contrato antigo.

**2. Dados em memória** (`application.yml:3`): H2 `mem:` perde tudo ao reiniciar, usa `sa` sem senha e não há driver de outro banco no `pom.xml`.

**3. API sem autenticação nem autorização**: não há Spring Security. Se não houver um gateway protegendo, qualquer um lista, altera, exclui e exporta fornecedores.

**4. Integração apontando para `localhost:9090`** (`application.yml:13`): usa HTTP e não há perfil de produção. Dá para sobrescrever por variável de ambiente, mas o padrão deveria falhar na subida.

## Importantes

- **Cliente HTTP sem timeout explícito nem tratamento de erro** (`ConsultaCadastralClient.java:19`): um provedor lento pode prender threads, e os erros dele viram 500.
- **Corrida na unicidade** (`FornecedorService.java:60`): dois POSTs simultâneos passam pela checagem. O `UNIQUE` protege o dado, mas o segundo recebe 500 em vez de 409.
- **Exportação corrompível** (`FornecedorExportador.java:24`): uma quebra de linha na razão social quebra o layout fixo. Encoding e acentos também precisam ser definidos com o consumidor.
- **Spring Boot 3.5.16**: pelo que sei, o suporte gratuito da linha 3.5 terminou em 30/06/2026. Planeje a ida para uma linha suportada. Também não pude confirmar online.
- **Listagem e exportação sem paginação**: ambas usam `findAll()`.
- **Operação**: não há health check, métricas, auditoria de alterações, CI nem configuração de deploy no diretório.
- **LGPD**: a razão social de empresário individual pode identificar uma pessoa física, o que reforça os itens de acesso e auditoria.

## O que está bom

Há validação de DV e restrição de unicidade, `ddl-auto: validate` com Flyway, `open-in-view: false`, DTOs separados da entidade e zeros à esquerda tratados no formato numérico.

## Próximo passo

Eu começaria pelo CNPJ, com a migration e testes incluindo `12ABC34501DE35`, e depois banco, segurança e timeouts. Para confirmar a suíte, rode `mvn test` ou autorize-me a rodar. **Não verifiquei se o projeto compila nem se os testes passam.** Quer que eu implemente a correção do CNPJ?
