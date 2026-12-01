---
name: cnpj-alfanumerico
description: Use ao criar, alterar, revisar ou migrar qualquer código, schema, API, integração, arquivo de layout ou teste que leia, valide, armazene, formate ou troque CNPJ, mesmo que o pedido não cite a mudança. Inclui alterações pequenas em entidades, DTOs ou cadastros (fornecedor, cliente, empresa) que tenham um campo CNPJ, e revisões de sistemas brasileiros.
---

# CNPJ alfanumérico

Desde 31/07/2026 a Receita Federal emite CNPJs com letras. Os numéricos continuam válidos, e os dois
formatos convivem. Até filiais novas de empresas antigas podem ter letras.

## Regra

- 14 posições: 12 com `[0-9A-Z]` e 2 dígitos verificadores numéricos. Regex: `[0-9A-Z]{12}[0-9]{2}`.
- A máscara não muda: `AA.AAA.AAA/AAAA-DD`.
- DV: módulo 11, cada caractere vale seu código ASCII menos 48 (`A` vale 17).
- `0001` não identifica a matriz para sempre, e a ordem da filial pode ter letras.

Detalhes e citações em `referencias/REGRAS.md`, fontes em `referencias/FONTES.md`.

## Use o algoritmo pronto

Em Java, copie `referencias/CnpjAlfanumerico.java`, ajuste o pacote e não reescreva o cálculo de
memória. Em outra linguagem, traduza esse arquivo e teste com os casos de `referencias/REGRAS.md`.

## Anti-padrões

| Não faça | Faça |
|---|---|
| `\d{14}` | `[0-9A-Z]{12}[0-9]{2}`, depois de normalizar |
| `Long`, `BigInteger`, `number` | `String` |
| `BIGINT`, `NUMERIC` | `VARCHAR(14)` ou `CHAR(14)` |
| `replaceAll("\\D", "")` | `replaceAll("[./-]", "")` e maiúsculas |
| `Character.getNumericValue(c)` | `c - '0'`, com o formato já validado |
| `Long.parseLong(cnpj)`, `%014d` | tratar como texto |
| CNPJ como número no JSON | string, após alinhar com o outro sistema |
| padding numérico em layout fixo | gravar os 14 caracteres |
| testes só com CNPJ numérico | incluir `12ABC34501DE35`, minúsculas, DV errado e letra no DV |

## Código novo

Siga a tabela e inclua testes com CNPJ alfanumérico e numérico.

## Alteração em código existente

Se o CNPJ **não** for o assunto do pedido:

1. Faça o que foi pedido.
2. **Não** mude o tipo, a coluna ou o contrato do CNPJ sem autorização.
3. Se o código tocado tiver um anti-padrão, avise no fim da resposta: o que não aceita letras, onde
   está e o que a correção envolve.

## Auditoria

1. Rode `bash .claude/skills/cnpj-alfanumerico/scripts/auditar.sh <caminho>` (ou o caminho de instalação
   da skill). Saída 1 significa risco ALTO.
2. Leia o código dos achados: o script usa padrões de texto, então há falsos positivos e omissões.
3. Procure o que ele não vê: regras em banco (triggers, procedures), telas com máscara numérica,
   planilhas, filas, relatórios, índices e sistemas de terceiros.
4. Relate por fluxo: entrada, normalização, validação, armazenamento, integração, saída e testes.

## Migração de dados

Converter `BIGINT` para `VARCHAR(14)` direto **perde os zeros à esquerda**: `191` deve virar
`00000000000191`. Use `LPAD(..., 14, '0')` e confira os dados antes de remover a coluna antiga.
Modelo em `templates/V__migrar_cnpj_alfanumerico.sql`. Não edite migration já aplicada.
