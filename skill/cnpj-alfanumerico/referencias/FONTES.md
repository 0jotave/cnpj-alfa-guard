# Fontes

Acesso em 01/12/2026. O hash é o SHA-256 do arquivo baixado.

| Fonte | O que sustenta | Situação |
|---|---|---|
| [Cálculo dos DVs do CNPJ alfanumérico, Receita Federal](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/documentos-tecnicos/cnpj/manual-dv-cnpj.pdf) | Algoritmo e exemplo `12.ABC.345/01DE-35` | Lido por inteiro. `7bb839f6…` |
| [Mesmo documento no Serpro](https://www.serpro.gov.br/menu/noticias/videos/calculodvcnpjalfanaumerico.pdf) | Idem | Arquivo idêntico, mesmo hash |
| [Código do Serpro (Java, Python, TypeScript)](https://www.serpro.gov.br/menu/noticias/videos/cnpj-alfanumerico.zip) | Código de referência e casos de teste | Lido o Java e parte do JavaScript. `c86335cb…` |
| [Perguntas e respostas, Receita Federal](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/perguntas-e-respostas/cnpj/cnpj-alfanumerico.pdf) | Formato, convivência, filiais e zeros à esquerda | Lidas as perguntas 1 a 41. `c59ab587…` |
| [CNPJ Alfanumérico, Receita Federal](https://www.gov.br/receitafederal/pt-br/acesso-a-informacao/acoes-e-programas/programas-e-atividades/cnpj-alfanumerico) | Cronograma: 31/07/2026 | Lido o trecho do cronograma |
| [Primeiro CNPJ alfanumérico, Ministério da Fazenda](https://www.gov.br/fazenda/pt-br/assuntos/noticias/2026/julho/receita-federal-gera-o-primeiro-cnpj-em-formato-alfanumerico/) | Emissão de `00.000.000/E08G-12` em 31/07 | Lido o trecho da notícia |
| [IN RFB 2.229/2024](http://normas.receita.fazenda.gov.br/sijut2consulta/link.action?idAto=141102) | Norma citada pelo FAQ (pergunta 26) | **Não lida:** a página abriu sem o texto da norma |

## Divergências encontradas

1. **FAQ, pergunta 23, Ex1:** `AA345678/0003-29` não confere com o algoritmo da própria Receita. O DV
   calculado é 86. Ex2 (`AA345678/000A-29`) e Ex3 (`12.345.678/000A-08`) conferem. Tratamos o Ex1
   como erro do documento.
2. **Minúsculas:** o código do Serpro recusa. O FAQ diz "letras maiúsculas". `isValido` recusa, e
   `normalizar` converte.
3. **Máscara parcial:** o código do Serpro aceita `90.024.778/000123`. Seguimos o Serpro.
