# Auditor: o que foi medido

`auditar.sh` é determinístico: a mesma entrada dá sempre o mesmo resultado, sem custo de IA.

## Armadilhas do exemplo-legado: 10/10

| Armadilha | Regra | Risco |
|---|---|---|
| 01 regex | R01 | ALTO |
| 02 `Long` na entidade | R02 | ALTO |
| 03 `BIGINT` | R03 | ALTO |
| 04 `replaceAll` | R04 | ALTO |
| 05 DV com `getNumericValue` | R05 | ALTO |
| 06 `parseLong` | R06 | ALTO |
| 07 `%014d` | R07 | ALTO |
| 08 JSON numérico | R08 | ALTO |
| 09 padding | R09 | MÉDIO |
| 10 fixtures numéricas | R10 | BAIXO |

**Este número é otimista:** quem escreveu as regras conhecia as armadilhas.

## Alvos de calibração

As regras foram ajustadas olhando para estes alvos. A medida oficial de precisão virá depois da matriz,
em um repositório ainda não visto, com uma única execução e sem ajuste posterior.

| Alvo | Resultado | Leitura |
|---|---|---|
| Código correto gerado por IA (`antes/`, 22 arquivos) | 0 achados | Sem falso positivo |
| `caelum-stella` 619d3cf7 (2023) | 3 ALTO, 10 BAIXO | As regexes antigas reais de CNPJ |
| `caelum-stella` 54ce3f9 (já adaptado) | 0 achados | Sem falso positivo |
| `JohnPitter/cnpj-alfanumerico` 88559ea | 2 ALTO | **Falsos positivos:** regex que reconhece o formato antigo de propósito |
| `klawdyo/validation-br` bcc3ff9 | 1 MÉDIO | Teste do formato numérico, aceitável |

A primeira versão não via `(\d{2})[.](\d{3})` e dava mais falsos positivos. As regras foram ajustadas
**depois** de rodar nesses alvos, então eles não são uma validação independente.

## Limites

- Padrões de texto em janelas de 6 linhas: não há análise de tipos nem de fluxo de dados.
- Um `Long` com nome sem "cnpj" (por exemplo, `documento`) não é visto.
- `c - '0'` não é apontado: é o cálculo oficial quando o formato já foi validado.
- Nenhum achado não prova compatibilidade.
