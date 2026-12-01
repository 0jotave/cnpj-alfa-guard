#!/usr/bin/env bash
# Hook PostToolUse: audita o arquivo recém-editado. Código 2 devolve o aviso ao Claude.
# Cada arquivo gera no máximo um aviso por sessão.
set -uo pipefail

entrada="$(cat)"
extrair() {
	printf '%s' "$entrada" | grep -oE "\"$1\"[[:space:]]*:[[:space:]]*\"([^\"\\]|\\\\.)*\"" | head -n 1 |
		sed -E 's/^"[^"]*"[[:space:]]*:[[:space:]]*"//; s/"$//'
}

arquivo="$(extrair file_path | tr '\\' '/' | tr -s '/')"
sessao="$(extrair session_id | tr -cd 'A-Za-z0-9-')"
[ -n "$arquivo" ] && [ -f "$arquivo" ] || exit 0

auditor="$(cd "$(dirname "$0")/../cnpj-alfa-guard" && pwd)/auditar.sh"
[ -f "$auditor" ] || exit 0

if achados="$(bash "$auditor" "$arquivo" --sem-relatorio)"; then
	exit 0
fi

marca="${TMPDIR:-/tmp}/cnpj-alfa-guard-$sessao-$(printf '%s' "$arquivo" | cksum | cut -d' ' -f1)"
[ -e "$marca" ] && exit 0
: > "$marca"

{
	echo "[cnpj-alfa-guard] O arquivo editado é incompatível com o CNPJ alfanumérico (emitido desde 31/07/2026):"
	printf '%s\n' "$achados" | grep '^ALTO'
	echo "Se você acabou de escrever esse trecho, corrija. Se ele já existia e está fora do pedido, não mude"
	echo "o tipo nem o contrato sem autorização: avise o usuário na resposta final."
} >&2
exit 2
