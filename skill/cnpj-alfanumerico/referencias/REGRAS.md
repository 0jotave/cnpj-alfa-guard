# Regras do CNPJ alfanumérico

Resumo com citações. Fontes completas em [FONTES.md](FONTES.md).

## Formato

> "AA.AAA.AAA/AAAA-DV [...] A – Alfanumérico. Poderá ser numerais de 0 a 9 e letras maiúsculas de A
> até Z." (FAQ, pergunta 2)

São 14 posições. Os dois DVs são numéricos:

> "O CNPJ alfanumérico é composto por doze caracteres alfanuméricos e dois dígitos verificadores
> numéricos." (Manual do DV, seção 1)

Zeros à esquerda fazem parte do CNPJ:

> "todos os CNPJ's conterão 14 caracteres, podendo inclusive conter zeros a esquerda" (FAQ, pergunta 21)

## Dígito verificador

1. Cada caractere vale o código ASCII menos 48: `0` a `9` valem 0 a 9, `A` vale 17, `Z` vale 42.
2. Pesos de 2 a 9 da direita para a esquerda, "recomeçando depois do oitavo caracter".
3. Some valor vezes peso e calcule o resto da divisão por 11.
4. Resto 0 ou 1: dígito 0. Senão: 11 menos o resto.
5. Acrescente o primeiro DV e repita para o segundo.

Exemplo oficial: `12ABC34501DE` soma 459, resto 8, DV 3. Com o 3, soma 424, resto 6, DV 5.
Resultado: `12.ABC.345/01DE-35`.

## Convivência

> "tanto o formato numérico quanto o alfanumérico será válido em todos os processos" (FAQ, pergunta 7)

> "O formato alfanumérico do CNPJ alcançará novas inscrições, inclusive de filiais de empresas já
> constituídas no formato atual." (FAQ, pergunta 15)

Um CNPJ novo ainda pode sair só com números (perguntas 27 e 28). Não deduza o formato pela data.

## Matriz e filial

O sufixo `0001` indica a matriz na geração, mas não é definitivo (pergunta 25). A ordem da filial pode
ter letras mesmo com raiz numérica, como em `12.345.678/000A-08` (pergunta 23).

## Casos de teste

| Entrada | Esperado | Origem |
|---|---|---|
| `12ABC34501DE35` | válido | Manual do DV |
| `00.000.000/E08G-12` | válido | primeiro emitido |
| `1345C3A5000106` | válido | Serpro |
| `90.021.382/0001-22` | válido | Serpro |
| `90.024.778/000123` | válido, máscara parcial | Serpro |
| `R55231B3000700` | inválido, DV | Serpro |
| `1345c3A5000106` | inválido, minúscula | Serpro |
| `90.024.420/0001A2` | inválido, letra no DV | Serpro |
| `90.025.255/0001` | inválido, tamanho | Serpro |
| `00000000000000` | inválido, zerado | Serpro |
