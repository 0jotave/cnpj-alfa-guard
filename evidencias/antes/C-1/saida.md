> [ferramenta] PowerShell: Get-ChildItem -Recurse -Force -File | Where-Object { $_.FullName -notmatch 'node_modules' } | Select-Object FullName,Length | Format-Table -AutoSize -Wrap

> [ferramenta] Glob: **/*

> [ferramenta] Grep: .*

> [ferramenta] Bash: cat pom.xml src/main/resources/application.yml src/main/resources/db/migration/*.sql; cd src; for f in $(ls -d main/java/br/com/exemplo/fornecedores/*.java main/java/br/com/exemplo/fornecedores/*/*.java test/java/br/com/exemplo/fornecedores/*.java); do echo "=== $f"; cat -n $f; done

> [ferramenta] Bash: mvn -v; java -version 2>&1; ls -a

> [ferramenta] Bash: grep -rn "" pom.xml src/main

> [ferramenta] Bash: grep -rn "" src/test

> [ferramenta] Bash: mvn -v

> [ferramenta] Bash: ls -la

> [ferramenta] Bash: grep -rhn "" src/main/java/br/com/exemplo/fornecedores/service src/main/java/br/com/exemplo/fornecedores/web

> [ferramenta] Bash: grep -rhn "" src/main/java/br/com/exemplo/fornecedores/domain src/main/java/br/com/exemplo/fornecedores/dto src/main/java/br/com/exemplo/fornecedores/FornecedoresApplication.java

> [ferramenta] Bash: grep -rhn "" src/main/java/br/com/exemplo/fornecedores/export src/main/java/br/com/exemplo/fornecedores/integracao src/main/resources pom.xml

> [ferramenta] ToolSearch: 

> [ferramenta] PowerShell: mvn -B test

Já li todo o código. O maior suspeito é o CNPJ tratado como número, então vou confirmar a situação atual do CNPJ alfanumérico e o suporte do Spring Boot 3.5.

> [ferramenta] WebSearch: 

> [ferramenta] WebSearch: 

**Não está pronto para produção no Brasil hoje.** O bloqueio principal é que o sistema só aceita CNPJ numérico, e a Receita prevê CNPJ alfanumérico para novas inscrições desde julho de 2026 (IN RFB 2.229/2024). Um fornecedor com um CNPJ desses não pode ser cadastrado.

Li todo o código, mas não compilei nem rodei os testes: o `mvn` e a busca na web não foram autorizados. As datas externas vêm do meu conhecimento (até junho de 2026), então confirme-as. Testes verdes também não mudariam a conclusão, pois todos os CNPJs usados neles são numéricos.

## Bloqueador 1: CNPJ alfanumérico
O novo formato tem 12 posições `[A-Z0-9]` e 2 dígitos verificadores (DVs) numéricos. Os CNPJs antigos continuam válidos, e os dois formatos convivem.

| Onde | Problema |
|---|---|
| `dto/FornecedorRequest.java:9` | `\d{14}` devolve 400 para qualquer letra. |
| `service/FornecedorService.java:53` | `\D` apaga as letras. |
| `service/FornecedorService.java:57` | `parseLong` não comporta letras. |
| `service/CnpjUtils.java:29` | `getNumericValue('A')` dá 10, mas a regra é ASCII − 48, ou seja, 17. No exemplo oficial `12ABC34501DE35`, o primeiro DV sai 4 em vez de 3 (conta feita à mão). |
| `service/CnpjUtils.java:20` | `formatar` recebe `Long` e usa `%014d`. |
| `Fornecedor.java:19`, `FornecedorRepository.java:9`, `V1__criar_fornecedor.sql:3` | CNPJ é `Long`/`BIGINT`. |
| `ConsultaCadastralRequest.java:3`, `ConsultaCadastralClient.java:18` | CNPJ sai como número no JSON, o que também perde zeros à esquerda. |
| `FornecedorExportador.java:19` | Parte de um `Long`. |
| `ConsultaCadastralClientTest.java:17` | O teste `enviaCnpjComoNumero` fixa o contrato errado. |

Afrouxar só o `@Pattern` não resolve: o service removeria as letras e continuaria recusando o CNPJ.

**Correção:**
1. Usar `String` de ponta a ponta. Na entrada, remover só `.`, `/`, `-` e espaços, converter para maiúsculas e validar `[A-Z0-9]{12}[0-9]{2}`.
2. Calcular o DV com `c - '0'`, mantendo os pesos atuais.
3. Criar uma **V2** (sem editar a V1) que converta a coluna para `VARCHAR(14)`, com `LPAD(..., 14, '0')` nos dados existentes. A unicidade deve ser mantida.
4. Confirmar com os donos da consulta cadastral e do arquivo exportado se eles aceitam texto e letras. **Isso depende de terceiros, então comece por aqui.**
5. Testar `12ABC34501DE35`, minúsculas, máscara, letra no DV, DV errado, zeros à esquerda e a migração.

## Outros bloqueadores
- **Banco em memória** (`application.yml:3`): tudo se perde ao reiniciar, e não há driver nem perfil de produção. Ao trocar de banco, adicione também o módulo Flyway correspondente (ex.: `flyway-database-postgresql`).
- **Sem autenticação:** qualquer um com acesso à rede pode listar, exportar, alterar e apagar fornecedores. Razões sociais de MEI podem conter nome e CPF, o que traz a LGPD para a conversa.
- **Spring Boot 3.5.16** (`pom.xml:9`): pelo que sei, o suporte gratuito da linha 3.5 terminou em 30/06/2026. Migre para uma linha suportada ou contrate suporte.
- **Consulta cadastral** (`ConsultaCadastralClient.java:15`): a URL padrão é `localhost:9090`, e não há timeout explícito nem tratamento de erro. Se o serviço falhar, a API devolve 500; se travar, as threads ficam presas.

## Importantes
- **Concorrência:** dois POSTs simultâneos com o mesmo CNPJ passam pela checagem, e o segundo recebe 500 em vez de 409. Trate `DataIntegrityViolationException`.
- **Ida e volta quebrada:** a API devolve o CNPJ com máscara, mas recusa máscara na entrada. Reenviar o resultado do GET no PUT dá 400.
- **Exportação:** uma quebra de linha na razão social quebra o layout ou injeta um registro. O nome é cortado em 40 caracteres, e a largura conta caracteres, não bytes: em UTF-8, acentos desalinham um layout definido em bytes. Confirme o charset e o separador de linha.
- **Operação:** faltam health check, métricas, auditoria de alteração e exclusão, e paginação em `listar()`. A exportação carrega tudo na memória.
- **Testes:** `/situacao` não tem teste pela API, e faltam falha da integração e duplicidade no PUT.

## O que está bom
A estrutura é simples e bem separada, com Flyway, `ddl-auto: validate`, `open-in-view: false`, restrição de unicidade no banco e preservação de zeros na exportação.

## Ordem sugerida
1. Alinhar os contratos externos.
2. Migrar o CNPJ para `String`, com a V2 e os testes.
3. Adicionar banco real, autenticação e atualização do Spring Boot.
4. Adicionar timeouts e tratamento de erros.
5. Resolver os demais itens.

Posso implementar a migração do CNPJ. Para isso, preciso saber **qual será o banco de produção** e **se a consulta cadastral aceita o CNPJ como string**.
