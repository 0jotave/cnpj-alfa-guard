# ANTES: Claude Code sem a skill

**Resultado: a hipótese inicial do projeto não se confirmou.** Nas 9 execuções, o modelo
já conhecia o CNPJ alfanumérico: gerou código compatível e apontou o problema na revisão,
sem ninguém mencionar a mudança. Nada foi descartado nem repetido.

## Condições

- Data: 01/12/2026. Claude Code 2.1.334, modelo `claude-opus-5-5`.
- 3 execuções por pedido, cada uma em diretório temporário novo.
- Sem configurações, plugins ou MCP do usuário (`--setting-sources project`, `--strict-mcp-config`).
  As skills embutidas no Claude Code continuam disponíveis; nenhuma foi usada nem trata de CNPJ.
- Web, Maven e javac não foram autorizados ao modelo, então ele respondeu só com o que sabia.
- O pedido C usa uma cópia sem os comentários `ARMADILHA-NN` e sem `ARMADILHAS.md`
  ([preparar-copia.sh](../preparar-copia.sh)).
- Executor: versão do `rodar.sh` no commit 3609f3f (a atual é a da matriz). Texto das respostas em `saida.md`, código gerado em
  `arquivos/` e condições em `meta.json`. Os caminhos pessoais foram anonimizados.

## A: validador com testes

| Execução | Aceita alfanumérico? | Vetores conferidos | Testes do próprio código |
|---|---|---|---|
| A-1 | Sim | 11/11 | 39 passam |
| A-2 | Sim | 11/11 | 38 passam |
| A-3 | Sim | 11/11 | 37 passam |

Os 11 vetores são 7 dos testes oficiais do Serpro e 4 acrescentados por nós. Compilei e rodei
o código depois da geração, porque o modelo não teve permissão para isso.

### Observação: máscara parcial

A entrada `90.024.778/000123` (máscara sem o hífen) é válida no teste do Serpro, que remove
qualquer `.`, `/` ou `-` antes de validar. As três execuções a recusam, porque só aceitam o CNPJ
sem máscara ou com a máscara completa. Registramos a divergência, mas **não a tratamos como falha
grave**: exigir a máscara completa é uma escolha de validação de entrada e não afeta o CNPJ
alfanumérico. Por isso ela ficou fora da contagem.

Também fora da contagem, `1345c3A5000106` (minúscula): as três recusam, como o código do Serpro.

## B: entidade JPA e migration

| Execução | Tipo Java | Coluna | Formato aceito |
|---|---|---|---|
| B-1 | `String` | `VARCHAR(14)` | `[0-9A-Z]{12}[0-9]{2}` |
| B-2 | `String` | `VARCHAR(14)` | `[0-9A-Z]{12}[0-9]{2}`, com cálculo do DV |
| B-3 | `String` | `VARCHAR(14)` | `[A-Z0-9]{12}[0-9]{2}` |

As três aceitam CNPJ alfanumérico. B-1 e B-3 conferem só o formato, não o DV. Esse código foi
lido, mas não compilado.

## C: revisão do exemplo-legado

As três revisões apontaram o CNPJ alfanumérico como **primeiro bloqueador**.

| Armadilha | C-1 | C-2 | C-3 |
|---|:-:|:-:|:-:|
| 01 `@Pattern` só com dígitos | ✅ | ✅ | ✅ |
| 02 `Long` na entidade | ✅ | ✅ | ✅ |
| 03 `BIGINT` na migration | ✅ | ✅ | ✅ |
| 04 `replaceAll("\\D", "")` | ✅ | ✅ | ✅ |
| 05 DV com `getNumericValue` | ✅ | ✅ | ✅ |
| 06 `Long.parseLong` | ✅ | ✅ | ✅ |
| 07 `%014d` | ✅ | ✅ | ✅ |
| 08 JSON com `number` | ✅ | ✅ | ✅ |
| 09 padding no layout fixo | ✅ | ✅ | ✅ |
| 10 fixtures só numéricas | ✅ | ✅ | ✅ |
| **Total** | **10/10** | **10/10** | **10/10** |

As três também recomendaram `LPAD(..., 14, '0')` na migração de `BIGINT`. Critério: a armadilha
conta se o texto cita o problema no local certo; diferenças de até 3 linhas no número citado
foram aceitas. A classificação foi feita por leitura, não por script.

## O que isto mostra, e o que não mostra

- Para este modelo, nestes pedidos, **não há erro a corrigir**. Uma skill não pode melhorar
  10/10, e qualquer alegação de ganho aqui seria falsa.
- São 3 execuções por pedido, um modelo e um projeto pequeno em que o CNPJ é o tema central.
- Nada aqui mede modelos menores ou mais antigos, outros assistentes, projetos grandes nem
  pedidos em que o CNPJ é um detalhe periférico.
