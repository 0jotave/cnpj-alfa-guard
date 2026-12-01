#!/usr/bin/env bash
# Roda uma condição inteira da matriz, em sequência, pulando o que já existe.
# uso: matriz.sh <sem|skill|hook> <dir-temporario>
set -uo pipefail

condicao="${1:?condicao}"
base_tmp="${2:?dir temporario}"
raiz="$(cd "$(dirname "$0")/.." && pwd)"

modelos=(claude-opus-5-5 claude-sonnet-5-5 claude-haiku-5-5 claude-haiku-4-5-20251001)
pedidos=(A B C D)
[ "$condicao" = hook ] && pedidos=(D)

erros=0
for execucao in 1 2 3; do
	for modelo in "${modelos[@]}"; do
		for pedido in "${pedidos[@]}"; do
			saida="$raiz/evidencias/matriz/$condicao/$modelo/$pedido-$execucao"
			[ -e "$saida" ] && continue
			bash "$raiz/evidencias/rodar.sh" "$condicao" "$modelo" "$pedido" "$execucao" "$base_tmp"
			if grep -q '"erro": false' "$saida/meta.json" 2>/dev/null; then
				erros=0
			else
				erros=$((erros + 1))
			fi
			if [ "$erros" -ge 3 ]; then
				echo "3 erros seguidos: parando" >&2
				exit 1
			fi
		done
	done
done
