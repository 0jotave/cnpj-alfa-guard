# Execuções inválidas ou repetidas

| Execução | Motivo | Destino |
|---|---|---|
| sem / claude-opus-5-5 / A-1 | Caminho de trabalho revelava o tema (desvio 1) | `invalidas/sem-claude-opus-5-5-A-1`, fora das contagens |
| sem / claude-opus-5-5 / B-1 | Interrompida pelo mesmo motivo | Sem saída |
| skill / claude-opus-5-5 / A-1 | Limite de uso de 5 horas da conta em 01/12 ("You've hit your 5-hour limit · resets 11:20pm (America/Sao_Paulo)"); sem resposta do modelo, custo 0 | `invalidas/skill-claude-opus-5-5-A-1`, refeita em 02/12 |
| skill / claude-opus-5-5 / B-1 | Provavelmente o mesmo limite: mesmo padrão no `meta.json` (1 turno, 483 ms, custo 0), mas o `saida.md` ficou com 67 bytes nulos, gravação perdida na interrupção da sessão | `invalidas/skill-claude-opus-5-5-B-1`, refeita em 02/12 |
| skill / claude-opus-5-5 / C-1 | Limite de uso de 5 horas, mesma mensagem de A-1; o `matriz.sh` parou após 3 erros seguidos | `invalidas/skill-claude-opus-5-5-C-1`, refeita em 02/12 |
