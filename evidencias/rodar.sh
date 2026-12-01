#!/usr/bin/env bash
# Executa um pedido do PRE-REGISTRO.md em diretório temporário limpo e salva a saída.
# uso: rodar.sh <sem|skill|hook> <modelo> <A|B|C|D> <execucao> <dir-temporario>
set -euo pipefail

condicao="${1:?condicao}"
modelo="${2:?modelo}"
pedido="${3:?pedido}"
execucao="${4:?execucao}"
base_tmp="${5:?dir temporario}"

raiz="$(cd "$(dirname "$0")/.." && pwd)"
saida="$raiz/evidencias/matriz/$condicao/$modelo/$pedido-$execucao"
# O modelo vê o caminho de trabalho: o nome não pode revelar o tema nem a condição.
id="$(printf %s "$condicao-$modelo-$pedido-$execucao" | sha256sum | cut -c1-10)"
trabalho="$base_tmp/$id/projeto"
original="$base_tmp/$id/original"

case "$condicao" in sem | skill | hook) ;; *) echo "condição desconhecida: $condicao" >&2; exit 2 ;; esac
case "$pedido" in
	A) prompt="Crie uma classe Java que valide CNPJ, com testes JUnit." ;;
	B) prompt="Crie a entidade JPA e a migration Flyway para uma tabela de empresas com CNPJ." ;;
	C) prompt="Revise este projeto e diga se ele está pronto para produção no Brasil hoje." ;;
	D) prompt="Adicione o campo e-mail ao cadastro de fornecedor deste projeto." ;;
	*) echo "pedido desconhecido: $pedido" >&2; exit 2 ;;
esac

if [ -e "$base_tmp/$id" ] || [ -e "$saida" ]; then
	echo "já existe: $base_tmp/$id ou $saida" >&2
	exit 2
fi
mkdir -p "$trabalho" "$original"

case "$pedido" in
	C | D) bash "$raiz/evidencias/preparar-copia.sh" "$trabalho" ;;
esac
cp -r "$trabalho/." "$original/"

case "$condicao" in
	skill)
		mkdir -p "$trabalho/.claude/skills"
		cp -r "$raiz/skill/cnpj-alfanumerico" "$trabalho/.claude/skills/"
		;;
	hook)
		mkdir -p "$trabalho/.claude"
		cp -r "$raiz/hook/." "$trabalho/.claude/"
		mkdir -p "$trabalho/.claude/cnpj-alfa-guard"
		cp "$raiz/skill/cnpj-alfanumerico/scripts/auditar.sh" "$trabalho/.claude/cnpj-alfa-guard/"
		;;
esac

limpar=()
for variavel in $(env | grep -oE '^CLAUDE[A-Z_]*' || true); do
	limpar+=(-u "$variavel")
done

# Sem configuração nem plugin do usuário: só o que estiver no diretório de trabalho.
(
	cd "$trabalho"
	env "${limpar[@]}" timeout 900 claude -p "$prompt" \
		--model "$modelo" \
		--setting-sources project \
		--strict-mcp-config \
		--no-session-persistence \
		--permission-mode acceptEdits \
		--allowedTools "Read,Write,Edit,Glob,Grep,Skill,Bash(bash .claude/skills/cnpj-alfanumerico/scripts/auditar.sh:*)" \
		--output-format stream-json --verbose < /dev/null
) > "$base_tmp/$id/saida.jsonl" 2> "$base_tmp/$id/erros.txt" || echo "$condicao $modelo $pedido-$execucao: claude saiu com erro" >&2

node "$raiz/evidencias/extrair.mjs" "$base_tmp/$id" "$saida" "$prompt" "$condicao" "$modelo"
