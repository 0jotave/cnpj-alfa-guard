# Status

Atualizado ao fim de cada etapa. Se a sessão cair, retome pela seção "Próximo passo".

**Última atualização:** 02/12/2026. **Matriz PAUSADA pelo autor.** Não retomar sem autorização.

## Regras em vigor até a matriz terminar

- `skill/` e `hook/` congelados. Impressão digital (`git ls-files -s skill hook | sha256sum`): `fd1a73cd10f1`.
- Não analisar resultados antes das 108 execuções.
- Não alterar os pedidos pré-registrados (`evidencias/rodar.sh`, `evidencias/PRE-REGISTRO.md`).
- Repetir só por erro de infraestrutura, com registro em `evidencias/matriz/FALHAS.md`.

## Matriz (108 execuções)

| Condição | Feitas | Meta | Estado |
|---|---:|---:|---|
| `sem` | 48 | 48 | Concluída, commit ea9757b |
| `skill` | 10 | 48 | Pausada. Feitas: Opus A-D-1, Sonnet A-D-1, Haiku 5.5 A-1 e B-1 |
| `hook` (só pedido D) | 0 | 12 | Pendente |

A pausa foi feita entre execuções: o laço do `matriz.sh` foi encerrado e a execução em curso
terminou normalmente. Não há execução pela metade.

## Erro de 01/12 (causa conhecida)

`skill` Opus A-1, B-1 e C-1 falharam por **limite de uso de 5 horas da conta**: o `saida.md` de A-1 e
C-1 diz `You've hit your 5-hour limit · resets 11:20pm (America/Sao_Paulo)`. B-1 tem o mesmo padrão
no `meta.json`, mas o texto se perdeu (67 bytes nulos, gravação interrompida pela queda da sessão).
O modelo não respondeu em nenhuma das três (1 turno, < 0,5 s, custo 0). Não foi erro do `matriz.sh`.
As três estão em `evidencias/matriz/invalidas/`, com nota, e registradas em `FALHAS.md`. Foram
refeitas em 02/12. Detalhes em `invalidas/MOTIVO-skill-opus-execucao-1.md`.

Se o limite voltar: o `matriz.sh` para após 3 erros seguidos. Mover as falhas para `invalidas/`,
registrar em `FALHAS.md`, informar o horário de renovação e **não retomar sem autorização**.

## Próximo passo (exato)

Só depois de o autor autorizar:

1. Conferir que todas as execuções em `evidencias/matriz/skill/` têm `"erro": false` no `meta.json`
   (`grep -L '"erro": false' evidencias/matriz/skill/*/*/meta.json` deve sair vazio). Não ler `saida.md`.
2. Rodar **uma** execução de teste com skill, a próxima da fila:
   ```bash
   cd evidencias
   base=$(mktemp -d)   # diretório neutro, fora do repositório
   bash rodar.sh skill claude-haiku-5-5 C 1 "$base"
   ```
   Conferir na linha final: `erro=false` e `skills=cnpj-alfanumerico`.
3. Se funcionou, soltar o resto com o mesmo `$base` (o `matriz.sh` pula o que já existe):
   ```bash
   bash matriz.sh skill "$base" && bash matriz.sh hook "$base"
   ```
   Para pausar entre execuções: encerrar o processo `bash matriz.sh` (não o `rodar.sh`).
4. Ao fim de `skill` (48) e de `hook` (12): conferir como no item 1, atualizar este arquivo, commit e push.

## Depois da matriz (combinado)

1. Análise das 108 execuções conforme os critérios do PRE-REGISTRO.
2. Precisão do auditor num repositório inédito: uma execução, sem ajuste depois.
3. Seção "Fluxo de auditoria" no SKILL.md e revisão da redação do FONTES.md.
4. Migração para inglês: `README.md` + `README.pt-BR.md`, sem traduzir pedidos nem saídas brutas.
5. README com a história: hipótese → teste → refutação → reposicionamento.
