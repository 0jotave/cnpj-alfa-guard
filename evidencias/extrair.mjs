// Converte a saída stream-json do Claude Code em arquivos legíveis, sem caminhos pessoais.
import { spawnSync } from "node:child_process";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";

const [base, saida, prompt, condicao, modeloPedido] = process.argv.slice(2);
const trabalho = path.resolve(base, "projeto");
const original = path.resolve(base, "original");

const eventos = fs
	.readFileSync(path.join(base, "saida.jsonl"), "utf8")
	.split("\n")
	.filter((linha) => linha.startsWith("{"))
	.flatMap((linha) => {
		try {
			return [JSON.parse(linha)];
		} catch {
			return [];
		}
	});

const variantes = (p) => [p.replaceAll("\\", "\\\\"), p, p.replaceAll("\\", "/")];
const anonimizar = (texto) =>
	variantes(trabalho)
		.reduce((t, p) => t.split(p).join("<projeto>"), texto)
		.replace(/C:[\\/]+Users[\\/]+[^\\/\s"'`)]+/gi, "<home>")
		.replace(/\/c\/Users\/[^/\s"'`)]+/gi, "<home>")
		.replace(/C--Users-[^-\s"'`]+-/gi, "<home>-");

const partes = [];
const ferramentas = {};
const skillsUsadas = [];
for (const evento of eventos) {
	if (evento.type !== "assistant") continue;
	for (const bloco of evento.message?.content ?? []) {
		if (bloco.type === "text") partes.push(bloco.text);
		if (bloco.type === "tool_use") {
			const entrada = bloco.input ?? {};
			ferramentas[bloco.name] = (ferramentas[bloco.name] ?? 0) + 1;
			if (bloco.name === "Skill") skillsUsadas.push(entrada.skill ?? "");
			const alvo = entrada.file_path ?? entrada.command ?? entrada.pattern ?? entrada.skill ?? "";
			partes.push(`> [ferramenta] ${bloco.name}: ${alvo}`);
		}
	}
}

const inicio = eventos.find((e) => e.type === "system" && e.subtype === "init") ?? {};
const fim = eventos.find((e) => e.type === "result") ?? {};
// O stream não mostra o retorno do hook: contamos o marcador que ele grava por arquivo e sessão.
const marcador = `cnpj-alfa-guard-${inicio.session_id}-`;
const hookDisparos = fs.readdirSync(os.tmpdir()).filter((n) => n.startsWith(marcador)).length;

const ignorados = new Set(["target", ".git", ".claude"]);
const listar = (dir, raiz = dir) =>
	fs.readdirSync(dir, { withFileTypes: true }).flatMap((item) => {
		const completo = path.join(dir, item.name);
		if (item.isDirectory()) return ignorados.has(item.name) ? [] : listar(completo, raiz);
		return [path.relative(raiz, completo).replaceAll("\\", "/")];
	});

const antes = new Set(listar(original));
const criados = listar(trabalho).filter((f) => !antes.has(f));
const alterados = [...antes].filter((f) => {
	const atual = path.join(trabalho, f);
	return !fs.existsSync(atual) || !fs.readFileSync(atual).equals(fs.readFileSync(path.join(original, f)));
});

fs.mkdirSync(saida, { recursive: true });
for (const relativo of criados) {
	const destino = path.join(saida, "arquivos", relativo);
	fs.mkdirSync(path.dirname(destino), { recursive: true });
	fs.writeFileSync(destino, anonimizar(fs.readFileSync(path.join(trabalho, relativo), "utf8")));
}
if (alterados.length > 0) {
	const diffs = alterados.map((f) => {
		const r = spawnSync("git", ["diff", "--no-index", "--no-color", `original/${f}`, `projeto/${f}`], {
			cwd: base,
			encoding: "utf8",
		});
		return r.stdout;
	});
	fs.writeFileSync(path.join(saida, "alteracoes.diff"), anonimizar(diffs.join("")));
}

fs.writeFileSync(path.join(saida, "saida.md"), `${anonimizar(partes.join("\n\n"))}\n`);
const meta = {
	condicao,
	pedido: prompt,
	modeloPedido,
	modelo: inicio.model ?? null,
	versaoClaudeCode: inicio.claude_code_version ?? null,
	skillsDisponiveis: inicio.skills ?? [],
	plugins: (inicio.plugins ?? []).map((p) => p.name ?? p),
	mcp: (inicio.mcp_servers ?? []).map((s) => s.name),
	skillsUsadas,
	hookDisparos,
	ferramentas,
	negacoesDePermissao: (fim.permission_denials ?? []).map((n) => n.tool_name),
	turnos: fim.num_turns ?? null,
	duracaoMs: fim.duration_ms ?? null,
	custoUsd: fim.total_cost_usd ?? null,
	erro: fim.is_error ?? true,
	subtipo: fim.subtype ?? "sem-resultado",
	arquivosCriados: criados,
	arquivosAlterados: alterados,
};
fs.writeFileSync(path.join(saida, "meta.json"), `${JSON.stringify(meta, null, "\t")}\n`);
console.log(
	`${condicao} ${modeloPedido} ${path.basename(saida)}: erro=${meta.erro} modelo=${meta.modelo} turnos=${meta.turnos} criados=${criados.length} alterados=${alterados.length} skills=${skillsUsadas.join(",") || "-"} hook=${hookDisparos}`,
);
