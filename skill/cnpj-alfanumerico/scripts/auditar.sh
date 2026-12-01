#!/usr/bin/env bash
# Procura código incompatível com o CNPJ alfanumérico.
# uso: auditar.sh <arquivo-ou-diretorio> [--saida relatorio.md | --sem-relatorio]
# Saída: 0 sem risco ALTO, 1 com risco ALTO, 2 erro de uso.
# Para ignorar uma linha, ponha nela: cnpj-alfa-guard:ignore
set -uo pipefail

alvo="${1:-}"
relatorio="relatorio-cnpj.md"
gravar=1
[ $# -gt 0 ] && shift
while [ $# -gt 0 ]; do
	case "$1" in
		--saida) relatorio="${2:?--saida exige um arquivo}"; shift 2 ;;
		--sem-relatorio) gravar=0; shift ;;
		*) echo "opção desconhecida: $1" >&2; exit 2 ;;
	esac
done
if [ -z "$alvo" ] || [ ! -e "$alvo" ]; then
	echo "uso: auditar.sh <arquivo-ou-diretorio> [--saida arquivo | --sem-relatorio]" >&2
	exit 2
fi

extensoes=(java sql xml yml yaml properties ts tsx js jsx json)
pastas=(target build dist node_modules .git .claude)

# Só arquivos que citam CNPJ entram na análise.
listar() {
	if [ -f "$alvo" ]; then
		local ext="${alvo##*.}" e
		for e in "${extensoes[@]}"; do
			[ "$e" = "$ext" ] && grep -il 'cnpj' -- "$alvo"
		done
		return
	fi
	if command -v rg > /dev/null 2>&1; then
		local args=() x
		for x in "${extensoes[@]}"; do args+=(-g "*.$x"); done
		for x in "${pastas[@]}"; do args+=(-g "!**/$x/**"); done
		rg -il --no-ignore --hidden "${args[@]}" 'cnpj' -- "$alvo"
	else
		local args=() x
		for x in "${extensoes[@]}"; do args+=("--include=*.$x"); done
		for x in "${pastas[@]}"; do args+=("--exclude-dir=$x"); done
		grep -ril "${args[@]}" 'cnpj' -- "$alvo"
	fi
}

arquivos=()
while IFS= read -r linha; do
	[ -n "$linha" ] && arquivos+=("${linha//\\//}")
done < <(listar | sort)

achados=""
if [ "${#arquivos[@]}" -gt 0 ]; then
	# Sem expressões {n}: o mawk padrão do Ubuntu não as suporta.
	achados="$(awk '
	function emitir(i, regra, risco, oque, correcao,    t) {
		if (teste && risco == "ALTO") risco = "MÉDIO"
		t = L[i]
		gsub(/\t/, " ", t)
		sub(/^ +/, "", t)
		gsub(/\|/, "\\|", t)
		gsub(/`/, "", t)
		if (length(t) > 110) t = substr(t, 1, 107) "..."
		printf "%s\t%s\t%s\t%d\t%s\t%s\t%s\n", risco, regra, arq, i, oque, correcao, t
	}
	function perto(i,    j) {
		if (nomeCnpj) return 1
		for (j = i - 6; j <= i + 6; j++)
			if (j >= 1 && j <= n && index(tolower(L[j]), "cnpj")) return 1
		return 0
	}
	function comentario(t) {
		return t ~ /^[ \t]*(\/\/|\*|\/\*|--|#|<!--)/
	}
	# Literal entre aspas com cara de CNPJ: 1 = só dígitos, 2 = com letra nas 12 primeiras posições.
	function tipoLiteral(q,    v, b) {
		v = q
		gsub(/[.\/-]/, "", v)
		if (length(v) != 14 || v ~ /[^0-9A-Z]/ || substr(v, 13) ~ /[^0-9]/) return 0
		b = substr(v, 1, 12)
		if (b ~ /[A-Z]/) return (b ~ /[0-9]/) ? 2 : 0
		return 1
	}
	function analisar(    i, l, s, r, lc, p, k, m, partes, tl) {
		if (arq == "") return
		base = tolower(arq)
		sub(/.*\//, "", base)
		ext = base
		sub(/.*\./, "", ext)
		nomeCnpj = index(base, "cnpj") > 0
		caminho = tolower(arq)
		teste = caminho ~ /(^|\/)(src\/test|test|tests|__tests__)\// || base ~ /(test|tests|spec)\.[a-z]+$/ || base ~ /\.(test|spec)\./
		for (i = 1; i <= n; i++) {
			l = L[i]
			if (index(l, "cnpj-alfa-guard:ignore")) continue
			if (comentario(l)) continue
			s = l
			gsub(/\\/, "", s)
			lc = tolower(s)
			p = perto(i)

			# r: regex simplificada, sem grupos e com [0-9] escrito como d.
			r = s
			gsub(/\[0-9\]/, "d", r)
			gsub(/\[\.\]/, ".", r)
			gsub(/[()?]/, "", r)
			if (p && (index(r, "d{14}") || index(r, "d{12}") || index(r, "d{2}.d{3}") || index(r, "d{2}d{3}d{3}") || \
				(index(lc, "cnpj") && tolower(r) ~ /match(es)?["\/]\^*d[+*]/)))
				emitir(i, "R01", "ALTO", "Regex aceita só dígitos", "Usar [0-9A-Z]{12}[0-9]{2} após normalizar")

			if (ext ~ /^(java|ts|tsx|js|jsx)$/ && lc !~ /(tamanho|tam|length|size|count|qtd|total|indice|index|peso|max|min)[a-z0-9_]*cnpj|cnpj[a-z0-9_]*(tamanho|length|size|count|qtd|total|indice|index|peso|max|min)/) {
				if (lc ~ /(^|[^a-z0-9_])(long|integer|int|biginteger|bigdecimal|double)[ \t]+[a-z0-9_]*cnpj/ || lc ~ /cnpj[a-z0-9_]*[?]?[ \t]*:[ \t]*(number|bigint)/) {
					if (caminho ~ /(dto|request|response|client|integra|payload|api|gateway)/)
						emitir(i, "R08", "ALTO", "Contrato de integração trata CNPJ como número", "Usar String no JSON, após alinhar com o outro sistema")
					else
						emitir(i, "R02", "ALTO", "CNPJ em tipo numérico", "Usar String de ponta a ponta")
				}
			}

			if (lc ~ /cnpj[a-z0-9_"\]]*[ \t]+(type[ \t]+)?(bigint|int8|integer|int|numeric|decimal|number)([^a-z0-9_]|$)/ && ext == "sql")
				emitir(i, "R03", "ALTO", "Coluna numérica para CNPJ", "VARCHAR(14) e migração com LPAD(..., 14, 0)")
			if (ext == "xml" && lc ~ /cnpj/ && lc ~ /type="(bigint|int|integer|numeric|decimal|number)/)
				emitir(i, "R03", "ALTO", "Coluna numérica para CNPJ", "VARCHAR(14) e migração com LPAD(..., 14, 0)")

			if (p && index(lc, "replace") && (index(s, "\"D\"") || index(s, "\"D+\"") || index(s, "/D/") || index(s, "/D+/") || index(s, "[^0-9]") || index(s, "[^d]")))
				emitir(i, "R04", "ALTO", "Limpeza apaga as letras do CNPJ", "Remover só a máscara: replaceAll(\"[./-]\", \"\")")

			if (p && (index(l, "getNumericValue") || index(l, "Character.digit(")))
				emitir(i, "R05", "ALTO", "Valor da letra errado no DV (A vira 10, o correto é 17)", "Usar o algoritmo de referência: ASCII menos 48")
			if (p && (index(l, "Character.isDigit") || index(l, "Character::isDigit") || index(l, "StringUtils.isNumeric(")))
				emitir(i, "R05", "MÉDIO", "Exige que os caracteres sejam dígitos", "Aceitar A-Z nas 12 primeiras posições")

			if ((p && (index(l, "Long.parseLong") || index(l, "Long.valueOf(") || index(l, "new BigInteger(") || index(l, "new BigDecimal("))) || \
				lc ~ /(integer\.parseint|parseint|number|bigint)\([a-z0-9_.]*cnpj/)
				emitir(i, "R06", "ALTO", "Converte CNPJ para número", "Manter como String")

			if (p && (index(l, "%014d") || index(l, "%14d") || (index(l, "DecimalFormat(") && index(l, "00000000000000"))))
				emitir(i, "R07", "ALTO", "Formatação numérica do CNPJ", "Formatar a String por posição")

			if (lc ~ /"[a-z0-9_]*cnpj[a-z0-9_]*"[ \t]*:[ \t]*[0-9]/)
				emitir(i, "R08", "ALTO", "CNPJ como número em JSON", "Enviar como string")
			if (ext ~ /^(yml|yaml|json)$/ && lc ~ /"?type"?[ \t]*:[ \t]*"?(integer|number)/ && i > 1 && tolower(L[i-1]) ~ /cnpj"?[ \t]*:/)
				emitir(i, "R08", "ALTO", "Schema declara CNPJ como número", "type: string")

			if (p && (index(s, "\"0\".repeat(14") || lc ~ /leftpad\([^)]*14/ || lc ~ /padstart\(14/))
				emitir(i, "R09", "MÉDIO", "Padding numérico supõe CNPJ sem zeros à esquerda", "Guardar e gravar os 14 caracteres como String")

			if (teste) {
				m = split(s, partes, /["\047]/)
				for (k = 2; k <= m; k += 2) {
					tl = tipoLiteral(partes[k])
					if (tl == 1 && !(arq in numerico)) { numerico[arq] = i; textoNum[arq] = l }
					if (tl == 2) alfa = 1
				}
			}
		}
	}
	FNR == 1 { analisar(); arq = FILENAME; n = 0 }
	{ sub(/\r$/, ""); n = FNR; L[n] = $0 }
	END {
		analisar()
		if (!alfa)
			for (a in numerico) {
				arq = a
				L[numerico[a]] = textoNum[a]
				emitir(numerico[a], "R10", "BAIXO", "Testes usam só CNPJ numérico", "Incluir 12ABC34501DE35 e outros alfanuméricos")
			}
	}
	' "${arquivos[@]}" | sort -t"$(printf '\t')" -k3,3 -k4,4n)"
fi

contar() { printf '%s' "$achados" | grep -c "^$1" || true; }
altos="$(contar ALTO)"
medios="$(contar MÉDIO)"
baixos="$(contar BAIXO)"

if [ -n "$achados" ]; then
	printf '%s\n' "$achados" | awk -F'\t' '{ printf "%s %s %s:%s %s -> %s\n", $1, $2, $3, $4, $5, $6 }'
fi
echo "CNPJ alfanumérico: $altos ALTO, $medios MÉDIO, $baixos BAIXO (${#arquivos[@]} arquivos citam CNPJ)"

if [ "$gravar" = 1 ]; then
	{
		echo "# Relatório de compatibilidade com o CNPJ alfanumérico"
		echo
		echo "Alvo: \`$alvo\`. Riscos: **$altos ALTO**, $medios MÉDIO, $baixos BAIXO."
		echo
		if [ -n "$achados" ]; then
			echo "| Risco | Regra | Local | Problema | Correção sugerida | Trecho |"
			echo "|---|---|---|---|---|---|"
			printf '%s\n' "$achados" | awk -F'\t' '{ printf "| %s | %s | `%s:%s` | %s | %s | `%s` |\n", $1, $2, $3, $4, $5, $6, $7 }'
		else
			echo "Nenhum padrão conhecido foi encontrado. Isso não prova compatibilidade."
		fi
	} > "$relatorio"
	echo "Relatório: $relatorio"
fi

[ "$altos" -eq 0 ]
