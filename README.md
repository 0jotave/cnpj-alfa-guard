# cnpj-alfa-guard

Auditor de CI e skill para Claude Code que encontram código Java/SQL incompatível com o CNPJ
alfanumérico. **Em construção**: README provisório.

## O que já foi medido

A hipótese inicial era que assistentes de IA ainda geram código no padrão antigo de CNPJ. Ela foi
[testada e refutada](evidencias/antes/RESUMO.md) no Opus 5.5: 9 de 9 execuções corretas sem ajuda.
Uma matriz com outros modelos está em andamento, com [pré-registro](evidencias/PRE-REGISTRO.md).

**Observação:** nesse teste, os validadores gerados recusaram a máscara parcial
`90.024.778/000123`, que o teste do Serpro aceita. É uma diferença de rigor na entrada, não uma
falha grave.
