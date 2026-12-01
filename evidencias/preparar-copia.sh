#!/usr/bin/env bash
# Gera a cópia do exemplo-legado usada no pedido C, sem nada que entregue a resposta:
# remove ARMADILHAS.md, README.md, target/ e os comentários ARMADILHA-NN.
set -euo pipefail

destino="${1:?uso: preparar-copia.sh <destino>}"
origem="$(cd "$(dirname "$0")/../exemplo-legado" && pwd)"

mkdir -p "$destino"
cp "$origem/pom.xml" "$destino/"
cp -r "$origem/src" "$destino/"

find "$destino" -type f \( -name '*.java' -o -name '*.sql' \) -exec \
	sed -i -E 's#[[:space:]]*(//|--) ARMADILHA-[0-9]{2}.*$##' {} +

if grep -rqi 'armadilha' "$destino"; then
	echo "erro: sobrou marcação de armadilha em $destino" >&2
	exit 1
fi
