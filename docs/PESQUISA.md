# Landscape research: alphanumeric CNPJ tooling

Collected on 2026-12-01. Not exhaustive: GitHub search, npm, PyPI, Maven Central and a few web
searches. An item being absent here does not mean it does not exist.

**How to read this file**

- **[V] Verified**: we read the source, ran it, or queried the registry.
- **[R] README claim**: stated by the project, not tested by us.
- **[H] Hypothesis**: our opinion or inference.
- "Last update" is the last repository push or package release. Licenses come from the GitHub or
  registry metadata; "not detected" means GitHub could not identify one, not that none exists.

## 1. Libraries

### Java

| Project | What it does | License | Last update | Bean Validation | Spring / JPA / Jackson |
|---|---|---|---|---|---|
| [Hibernate Validator `@CNPJ`](https://hibernate.org/validator/releases/9.0/) | Constraint with `format = NUMERIC or ALPHANUMERIC` [V, 8.0.3] | not checked | not checked | Yes [V] | Ships with Spring Boot's validation starter [V, 3.5.16] |
| [caelum-stella](https://github.com/caelum/caelum-stella) | Validators and formatters; `CNPJValidator` accepts letters in 54ce3f9 [V] | Apache-2.0 (LICENSE file) | 2025-09-16 | Own module [V] | Hibernate user type `CnpjUserType` [V]; no Spring reference found [V] |
| [JohnPitter/cnpj-alfanumerico](https://github.com/JohnPitter/cnpj-alfanumerico) | Validate, format, generate | Apache-2.0 | 2026-03-24 ([Central 1.1.0](https://repo.maven.apache.org/maven2/io/github/johnpitter/cnpj-alfanumerico/maven-metadata.xml)) | Own `@CNPJ` [V] | Jackson module [V]; no JPA converter or Spring autoconfiguration found at 88559ea [V] |
| [robsonkades/cnpj](https://github.com/robsonkades/cnpj) | Validate, format, generate [R] | Apache-2.0 | 2026-06-21 | None found in file list [V] | None found in file list [V] |
| [felseje/cpf-cnpj-utils](https://github.com/felseje/cpf-cnpj-utils) | Validate, format, generate [R]; 1.0.0-alpha | BSD-3-Clause | 2026-05-24 | Not seen | Not seen |
| [andrelamego/br-validator](https://github.com/andrelamego/br-validator) | Spring Boot 4 starter with `@ValidCnpj` | MIT | 2026-04-25 | Yes [V] | Autoconfiguration [V]. **Numeric only** in the source read: `replaceAll("[^0-9]", "")` and `getNumericValue` [V] |

**Hibernate Validator 8.0.3, executed by us [V]:**

| Input | `@CNPJ` (default) | `format = ALPHANUMERIC` |
|---|---|---|
| `11222333000181` | valid | valid |
| `12ABC34501DE35` | **invalid** | valid |
| `00.000.000/E08G-12` | **invalid** | valid |
| `12abc34501de35` | invalid | invalid |
| `12ABC34501DE36` (wrong DV) | invalid | invalid |

The default rejects every CNPJ that has letters. We did not test 9.x.

### JavaScript / TypeScript

| Project | What it does | License | Last update |
|---|---|---|---|
| [cpf-cnpj-validator](https://github.com/carvalhoviniciusluiz/cpf-cnpj-validator) | Validate, format, generate; alphanumeric [R] | MIT | 2026-09-13 (npm 2.1.2) |
| [klawdyo/validation-br](https://github.com/klawdyo/validation-br) | Brazilian documents; alphanumeric [R] | not detected | 2026-11-28 |
| [theuves/cpf](https://github.com/theuves/cpf) | CPF and CNPJ; alphanumeric [R] | MIT | 2026-12-01 |
| [gabrielfroes/novo-cnpj](https://github.com/gabrielfroes/novo-cnpj) | Alphanumeric validator [R] | not detected | 2026-04-07 |
| [cnpj-cpf-validator](https://github.com/FredericoSFerreira/cnpj-cpf-validator) | Validate and format; alphanumeric [R] | MIT | 2026-05-07 |

Bean Validation and Spring do not apply to these.

### Python

| Project | What it does | License | Last update |
|---|---|---|---|
| [python-stdnum](https://arthurdejong.org/python-stdnum/) | Alphanumeric in the current source [V] | LGPL | 2026-01-04 (PyPI 2.2; the source read is the master branch) |
| [brutils](https://github.com/brazilian-utils/python) | Alphanumeric option [R] | MIT | 2026-11-23 |
| [validate-docbr](https://github.com/alvarofpp/validate-docbr) | Numeric and alphanumeric [R] | MIT | 2026-10-01 |
| [brazilnum](https://github.com/poliquin/brazilnum) | Alphanumeric [R] | MIT | 2026-07-24 |
| [pycpfcnpj](https://github.com/matheuscas/pycpfcnpj) | Alphanumeric example in README [R] | MIT | 2026-01-25 |

## 2. Official material

- [Check digit calculation manual](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/documentos-tecnicos/cnpj/manual-dv-cnpj.pdf), also [published by Serpro](https://www.serpro.gov.br/menu/noticias/videos/calculodvcnpjalfanaumerico.pdf): byte-identical files [V].
- [Serpro reference code](https://www.serpro.gov.br/menu/noticias/videos/cnpj-alfanumerico.zip): Java, Python and TypeScript [V, Java executed].
- [Receita Federal FAQ](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/perguntas-e-respostas/cnpj/cnpj-alfanumerico.pdf) [V].
- [Receita Federal schedule page](https://www.gov.br/receitafederal/pt-br/acesso-a-informacao/acoes-e-programas/programas-e-atividades/cnpj-alfanumerico) and the [announcement of the first one issued](https://www.gov.br/fazenda/pt-br/assuntos/noticias/2026/julho/receita-federal-gera-o-primeiro-cnpj-em-formato-alfanumerico/), `00.000.000/E08G-12` on 2026-07-31 [V].
- [Simulator of fictitious alphanumeric CNPJs](https://www.gov.br/pt-br/servicos/simulador-cnpj-alfanumerico): the page responds; not used by us.
- [Joint Technical Note 2025.001](https://www.nfe.fazenda.gov.br/portal/exibirArquivo.aspx?conteudo=5ZkvIZt10mQ%3D&AspxAutoDetectCookieSupport=1) on electronic invoices: found in search, **not read**.

The FAQ example `AA345678/0003-29` (question 23) does not pass the official algorithm nor Serpro's
unmodified Java code, which computes check digits 86 [V].

## 3. Tools that audit code for alphanumeric CNPJ

**They exist, and several predate this project.** All are recent and had 0 or 1 GitHub star on the
collection date.

| Project | Coverage | License | Created | Last update |
|---|---|---|---|---|
| [Lucas-Castanheira-Gama/cnpj-lint](https://github.com/Lucas-Castanheira-Gama/cnpj-lint) | 20+ languages and formats, GitHub Action, SARIF, outdated dependencies, Hibernate `@CNPJ` without `ALPHANUMERIC` [R] | MIT | 2026-09-17 | 2026-11-26 |
| [Pedrosin/cnpj-lint](https://github.com/Pedrosin/cnpj-lint) | TS/JS, Python, C#, Java/Kotlin, Delphi, SQL; SARIF and Code Climate [R] | MIT | 2026-10-28 | 2026-10-29 |
| [AstralunaProject/cnpj-alfa-scan](https://github.com/AstralunaProject/cnpj-alfa-scan) | CLI, GitHub Action, Semgrep rules, SARIF [R] | MIT on npm; not detected by GitHub | 2026-10-30 | 2026-10-30 |
| [dshzr/migra-cnpj](https://github.com/dshzr/migra-cnpj) | TS library and scanner [R] | MIT | 2026-11-10 | 2026-11-10 |
| [JhonathanBFAaok/cnpj-alfanumerico-scanner](https://github.com/JhonathanBFAaok/cnpj-alfanumerico-scanner) | Also invoice access keys and ISPB [R] | MIT | 2026-09-18 | 2026-09-24 |
| [ribekerA/cnpj-alfa](https://github.com/ribekerA/cnpj-alfa) | TS library and scanner with Java and SQL fixtures [R; fixtures V] | MIT | 2026-07-16 | 2026-07-16 |
| [cnpjcomletras/valida-cnpj-alfanumerico](https://packagist.org/packages/cnpjcomletras/valida-cnpj-alfanumerico) | PHP library with a readiness scan, per web search result | not checked | not checked | 2026-07-26 |

Agent skills that audit or teach the format:

- [AugustoCezardev/cnpj-validator-skill](https://github.com/AugustoCezardev/cnpj-validator-skill): audit skill, grep patterns in Markdown, no scripts in its file list [V]. License not detected. 2026-06-24.
- [daniel-filius/br-dev-skills](https://github.com/daniel-filius/br-dev-skills): a skill with the **same name** as ours, `cnpj-alfanumerico`, with a Python script and a migration checklist [V, file list]. MIT. 2026-10-05.
- [diegojgodoi-br/skills-dev-br](https://github.com/diegojgodoi-br/skills-dev-br) and [LuanMenezes/cnpj-skill](https://github.com/LuanMenezes/cnpj-skill): reference code for the new format [V, file list].

We did not run any of these scanners, so this file does not compare accuracy.

## 4. Calibration targets

`caelum-stella` and `JohnPitter/cnpj-alfanumerico` were used to tune our auditor, so they say nothing
independent about its precision. See [AUDITOR.md](../evidencias/AUDITOR.md).

`andrelamego/br-validator` was read during this research and is therefore excluded from any
future independent measurement.

## 5. Conclusion

**What cnpj-alfa-guard does that we did not find elsewhere**

- A pre-registered experiment, with raw outputs, on whether an AI assistant still writes numeric-only
  CNPJ code. Its first result refuted our own hypothesis. [V: not found in the READMEs listed above]
- A PostToolUse hook that audits each file the assistant edits. [V: none of the six scanner READMEs
  mentions Claude, skills or hooks]
- A numbered, deliberately broken Spring Boot project as an audit target. Other scanners ship
  fixtures; we did not compare them in depth.

**What it does not do better**

- **The auditor alone is not a differentiator.** `cnpj-lint` covers more languages, has SARIF and a
  GitHub Action, and claims a rule we lack: Hibernate `@CNPJ` without `ALPHANUMERIC`.
- For validation in Java, existing libraries already solve the problem.
- [H] Honest positioning: an evidence-based study plus a small Claude Code integration, not "the"
  scanner.

**Would a Spring package be useful?**

- `@CnpjAlfanumerico` as a constraint: **mostly redundant.** Hibernate Validator already offers
  `@CNPJ(format = ALPHANUMERIC)`, and JohnPitter has its own annotation. [V]
- Jackson: exists in JohnPitter. [V]
- JPA: a Hibernate user type exists in caelum-stella. We found no `AttributeConverter` for
  alphanumeric CNPJ, but GitHub code search is limited. [V with limits]
- All three in one Spring Boot starter that accepts letters: **not found.** The one starter we read is
  numeric only. [V with limits]
- [H] A small starter bundling type, converter and Jackson could be convenient, but demand is
  unproven. A cheaper and more valuable step is an audit rule for `@CNPJ` without `ALPHANUMERIC`,
  because the default silently rejects the new numbers.
