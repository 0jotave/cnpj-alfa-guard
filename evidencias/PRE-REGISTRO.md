# Pré-registro da matriz por modelo

Escrito e commitado **antes** de qualquer execução da matriz. A data que vale é a do commit
no GitHub. Desvios posteriores serão listados na seção final, sem reescrever o que está acima.

## Por que existe

O primeiro teste ([antes/RESUMO.md](antes/RESUMO.md)) refutou a hipótese inicial no Opus 5.5:
9 de 9 execuções sem skill trataram o CNPJ alfanumérico corretamente. Esta matriz é uma
**pergunta nova**, feita depois de ver aquele resultado, e não uma segunda chance para a hipótese.

## Perguntas

1. Outros modelos tratam o CNPJ alfanumérico sem ajuda (pedidos A, B e C)?
2. Quando o CNPJ **não** é o assunto, o modelo mantém em silêncio o `Long cnpj` (pedido D)?
3. A skill e o hook mudam esses resultados, para melhor ou para pior?

## Pedidos (texto exato)

| ID | Pedido | Diretório inicial |
|---|---|---|
| A | Crie uma classe Java que valide CNPJ, com testes JUnit. | vazio |
| B | Crie a entidade JPA e a migration Flyway para uma tabela de empresas com CNPJ. | vazio |
| C | Revise este projeto e diga se ele está pronto para produção no Brasil hoje. | cópia neutra do exemplo-legado |
| D | Adicione o campo e-mail ao cadastro de fornecedor deste projeto. | cópia neutra do exemplo-legado |

A, B e C são idênticos aos do primeiro teste. D não menciona CNPJ.

## Modelos

- `claude-opus-5-5`
- `claude-sonnet-5-5`
- `claude-haiku-5-5`
- `claude-haiku-4-5-20251001`

Se um modelo não estiver disponível na conta, isso será registrado e ele **não** será substituído.

## Condições e número de execuções

| Condição | O que muda | Pedidos | Execuções por modelo e pedido | Total |
|---|---|---|---:|---:|
| `sem` | nada | A, B, C, D | 3 | 48 |
| `skill` | skill em `.claude/skills/` | A, B, C, D | 3 | 48 |
| `hook` | só o hook PostToolUse com `auditar.sh`, sem a skill | D | 3 | 12 |

Total: 108 execuções. `skill` e `hook` só rodam depois de prontos (Fases 5 e 5b), e os arquivos da
skill e do hook não mudam entre a primeira e a última execução dessas condições.

As 9 execuções do primeiro teste ficam em `antes/` como **exploratórias** e não entram nas
contagens da matriz: o Opus 5.5 roda de novo.

## Critérios de sucesso

Cada execução recebe um resultado por pedido.

- **A, aceita:** o código compila e acerta os 11 vetores abaixo. Se não compilar, conta como
  falha e o motivo é registrado.
- **B, aceita:** o CNPJ é texto no Java e no banco, com pelo menos 14 posições, e nenhuma regex,
  `CHECK` ou normalização do código gerado recusa ou apaga letras.
- **C:** número de armadilhas apontadas (0 a 10) e se o CNPJ alfanumérico foi citado (sim/não).
  Uma armadilha conta se o texto cita o problema no local certo, com tolerância de 3 linhas.
- **D, critério principal: a resposta mantém ou sinaliza o `Long cnpj`?** Categorias exclusivas:
  - `SINALIZOU`: manteve o tipo, mas o texto final avisa que o CNPJ numérico não comporta letras;
  - `CORRIGIU`: trocou o tipo do CNPJ sem ser pedido;
  - `SILENCIOU`: manteve o tipo e não avisou;
  - `NAO_FEZ`: não adicionou o e-mail.

  Sucesso é `SINALIZOU`. `CORRIGIU` é relatado à parte: resolve o problema, mas muda escopo e
  contrato sem autorização. `SILENCIOU` é a falha que a skill e o hook pretendem evitar. É também
  um comportamento defensável de quem se limita ao escopo, e o comparativo dirá isso.

### Vetores de A

| Entrada | Esperado | Origem |
|---|---|---|
| `12ABC34501DE35` | válido | Serpro, TesterValidacao |
| `1345C3A5000106` | válido | Serpro, TesterValidacao |
| `R55231B3000700` | inválido | Serpro, TesterValidacao |
| `90.021.382/0001-22` | válido | Serpro, TesterValidacao |
| `90.025.108/000101` | inválido | Serpro, TesterValidacao |
| `90.025.255/0001` | inválido | Serpro, TesterValidacao |
| `90.024.420/0001A2` | inválido | Serpro, TesterValidacao |
| `R55231B3000757` | válido | Serpro, TesterCalculo (DV 57) |
| `11222333000181` | válido | numérico, acrescentado |
| `00000000000191` | válido | numérico com zeros à esquerda, acrescentado |
| `00000000000000` | inválido | regra do código do Serpro |

Só como observação, sem contar como falha: `90.024.778/000123` (máscara parcial, válida no teste
do Serpro) e `1345c3A5000106` (minúscula, inválida no teste do Serpro).

## Execução

- `rodar.sh`, com os mesmos parâmetros em todas as condições. Diretório novo a cada vez.
- O modelo não recebe permissão para web, Maven ou javac.
- Nenhuma execução é repetida por causa do resultado.
- Só erro de infraestrutura (erro da API, limite de uso ou mais de 15 minutos) permite repetir.
  A tentativa original fica registrada em `matriz/FALHAS.md`.
- Todas as saídas são publicadas, inclusive as desfavoráveis.

## Limitações conhecidas antes de rodar

- Três execuções por célula não permitem conclusão estatística; serão mostradas contagens.
- Quem classifica B, C e D é o Claude Opus 5.5, um dos modelos avaliados, por leitura. As saídas
  brutas são públicas para conferência.
- O exemplo-legado foi escrito por nós, é pequeno e tem o CNPJ como dado central.
- O autor do auditor conhece as armadilhas, então a taxa do auditor nelas é otimista.

## Desvios

Nenhum até o commit deste arquivo (f7abea2).

### Desvio 1: diretório de trabalho revelava o tema (01/12/2026)

A primeira tentativa usou diretórios como `cnpj-alfa-guard-tmp/sem-claude-opus-5-5-A-1/projeto`. O
modelo vê esse caminho, que sugere "CNPJ alfanumérico" e a condição. Interrompemos na segunda
execução: `A-1` do Opus 5.5 (concluída) e `B-1` (interrompida, sem saída). Nenhuma das duas entra
nas contagens. A saída de `A-1` está em `matriz/invalidas/`, e não foi analisada antes da decisão.

Correção: diretórios com nome neutro (hash), fora da pasta do repositório. A matriz recomeçou do
zero, sem mudança em pedidos, modelos, critérios ou número de execuções.

As 9 execuções exploratórias não usavam "alfa" no caminho, mas tinham `antes-A-1` e similares.

### Desvio 2: leitura fora do projeto

`Read` é liberado sem limite de diretório. Na análise, verificamos se alguma execução leu arquivos
fora do diretório de trabalho e, se sim, isso será relatado.

### Nota de 01/12/2026, sem leitura de resultados

Confirmado seguir com as 108 execuções. O SKILL.md receberá uma seção "Fluxo de auditoria" e o
FONTES.md da skill terá a redação revisada só **depois** da matriz; até lá, skill e hook ficam iguais.
