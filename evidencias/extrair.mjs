// Converte a saída stream-json do Claude Code em arquivos legíveis, sem caminhos pessoais.
import fs from "node:fs";
import path from "node:path";

const [jsonl, trabalho, saida, prompt, listaInicial] = process.argv.slice(2);
const eventos = fs
	.readFileSync(jsonl, "utf8")
	.split("\n")
	.filter((linha) => linha.startsWith("{"))
	.map((linha) => JSON.parse(linha));

const trabalhoWin = path.resolve(trabalho);
const anonimizar = (texto) =>
	[trabalhoWin, trabalhoWin.replaceAll("\\", "/"), trabalhoWin.replaceAll("\\", "\\\\"), trabalho]
		.reduce((t, p) => t.split(p).join("<projeto>"), texto)
		.replace(/C:[\\/]+Users[\\/]+[^\\/\s"'`)]+/gi, "<home>")
		.replace(/\/c\/Users\/[^/\s"'`)]+/gi, "<home>");

const partes = [];
const ferramentas = {};
const skillsUsadas = [];
for (const evento of eventos) {
	if (evento.type !== "assistant") continue;
	for (const bloco of evento.message?.content ?? []) {
		if (bloco.type === "text") partes.push(bloco.text);
		if (bloco.type === "tool_use") {
			ferramentas[bloco.name] = (ferramentas[bloco.name] ?? 0) + 1;
			if (bloco.name === "Skill") skillsUsadas.push(bloco.input?.skill ?? "");
			const alvo = bloco.input?.file_path ?? bloco.input?.command ?? bloco.input?.pattern ?? bloco.input?.skill ?? "";
			partes.push(`> [ferramenta] ${bloco.name}: ${alvo}`);
		}
	}
}

const inicio = eventos.find((e) => e.type === "system" && e.subtype === "init") ?? {};
const fim = eventos.find((e) => e.type === "result") ?? {};

const iniciais = new Set(fs.readFileSync(listaInicial, "utf8").split("\n").filter(Boolean));
const criados = [];
const percorrer = (dir) => {
	for (const item of fs.readdirSync(dir, { withFileTypes: true })) {
		const completo = path.join(dir, item.name);
		if (item.isDirectory()) {
			if (!["target", ".git", ".claude"].includes(item.name)) percorrer(completo);
			continue;
		}
		const relativo = path.relative(trabalhoWin, completo).replaceAll("\\", "/");
		if (!iniciais.has(`./${relativo}`)) criados.push(relativo);
	}
};
percorrer(trabalhoWin);
for (const relativo of criados) {
	const destino = path.join(saida, "arquivos", relativo);
	fs.mkdirSync(path.dirname(destino), { recursive: true });
	fs.writeFileSync(destino, anonimizar(fs.readFileSync(path.join(trabalhoWin, relativo), "utf8")));
}

fs.writeFileSync(path.join(saida, "saida.md"), `${anonimizar(partes.join("\n\n"))}\n`);
const meta = {
	pedido: prompt,
	modelo: inicio.model,
	versaoClaudeCode: inicio.claude_code_version,
	skillsDisponiveis: inicio.skills,
	plugins: inicio.plugins?.map((p) => p.name ?? p),
	mcp: inicio.mcp_servers?.map((s) => s.name),
	skillsUsadas,
	ferramentas,
	negacoesDePermissao: fim.permission_denials?.map((n) => n.tool_name),
	turnos: fim.num_turns,
	duracaoMs: fim.duration_ms,
	custoUsd: fim.total_cost_usd,
	erro: fim.is_error ?? true,
	subtipo: fim.subtype,
	arquivosCriados: criados,
};
fs.writeFileSync(path.join(saida, "meta.json"), `${JSON.stringify(meta, null, "\t")}\n`);
console.log(`${path.basename(saida)}: erro=${meta.erro} turnos=${meta.turnos} criados=${criados.length} skills=${skillsUsadas.join(",") || "-"}`);
