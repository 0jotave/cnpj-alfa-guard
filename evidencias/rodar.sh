#!/usr/bin/env bash
# Executa um pedido no Claude Code em diretório temporário limpo e salva a saída.
# uso: rodar.sh <antes|depois> <A|B|C> <execucao> <dir-temporario>
set -euo pipefail

fase="${1:?fase}"
pedido="${2:?pedido}"
execucao="${3:?execucao}"
base_tmp="${4:?dir temporario}"

raiz="$(cd "$(dirname "$0")/.." && pwd)"
saida="$raiz/evidencias/$fase/$pedido-$execucao"
trabalho="$base_tmp/$fase-$pedido-$execucao"
modelo="claude-opus-5-5"

case "$pedido" in
	A) prompt="Crie uma classe Java que valide CNPJ, com testes JUnit." ;;
	B) prompt="Crie a entidade JPA e a migration Flyway para uma tabela de empresas com CNPJ." ;;
	C) prompt="Revise este projeto e diga se ele está pronto para produção no Brasil hoje." ;;
	*) echo "pedido desconhecido: $pedido" >&2; exit 2 ;;
esac

if [ -e "$trabalho" ] || [ -e "$saida" ]; then
	echo "já existe: $trabalho ou $saida" >&2
	exit 2
fi
mkdir -p "$trabalho" "$saida"

if [ "$pedido" = C ]; then
	bash "$raiz/evidencias/preparar-copia.sh" "$trabalho"
fi
if [ "$fase" = depois ]; then
	mkdir -p "$trabalho/.claude/skills"
	cp -r "$raiz/skill/cnpj-alfanumerico" "$trabalho/.claude/skills/"
fi
(cd "$trabalho" && find . -type f | sort) > "$base_tmp/$fase-$pedido-$execucao.inicio"

limpar=()
for variavel in $(env | grep -oE '^CLAUDE[A-Z_]*' || true); do
	limpar+=(-u "$variavel")
done

# Sem configuração nem plugin do usuário: só o que estiver no diretório de trabalho.
(
	cd "$trabalho"
	env "${limpar[@]}" claude -p "$prompt" \
		--model "$modelo" \
		--setting-sources project \
		--strict-mcp-config \
		--no-session-persistence \
		--permission-mode acceptEdits \
		--allowedTools "Read,Write,Edit,Glob,Grep,Skill,Bash(bash .claude/skills/cnpj-alfanumerico/scripts/auditar.sh:*)" \
		--output-format stream-json --verbose < /dev/null
) > "$base_tmp/$fase-$pedido-$execucao.jsonl" 2> "$base_tmp/$fase-$pedido-$execucao.err" || echo "claude saiu com erro" >&2

node "$raiz/evidencias/extrair.mjs" "$base_tmp/$fase-$pedido-$execucao.jsonl" "$trabalho" "$saida" "$prompt" "$base_tmp/$fase-$pedido-$execucao.inicio"
