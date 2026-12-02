> [ferramenta] Bash: cd "<projeto>" && find . -type f -not -path "*/node_modules/*" -not -path "*/.git/*" | head -100 && wc -l $(find . -type f -not -path "*/node_modules/*" | head -100) | tail -1

> [ferramenta] Glob: **/*

The project handles CNPJ — loading the relevant skill.

> [ferramenta] Skill: cnpj-alfanumerico

> [ferramenta] Bash: cd "<projeto>"; bash .claude/skills/cnpj-alfanumerico/scripts/auditar.sh src; echo "EXIT=$?"

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Bash: cd "<projeto>"; bash .claude/skills/cnpj-alfanumerico/scripts/auditar.sh src

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralClient.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\FornecedorRepository.java

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjUtilsTest.java

> [ferramenta] Glob: relatorio-cnpj.md

**Não, o projeto não está pronto para produção no Brasil hoje.** Desde 31/07/2026 a Receita emite CNPJs com letras (ex.: `12.ABC.345/01DE-35`), e este sistema recusa todos eles. Isso já basta para bloquear o lançamento. Também há problemas de infraestrutura comuns a qualquer país.

## 1. CNPJ alfanumérico (bloqueante)

O CNPJ é tratado como número em todas as etapas. Um fornecedor com CNPJ novo não consegue ser cadastrado:

| Etapa | Onde | Problema |
|---|---|---|
| Entrada | `dto/FornecedorRequest.java:9` | `@Pattern("\\d{14}")` rejeita letras com 400, antes de qualquer outra regra. Também rejeita CNPJ com máscara, o que torna inútil a limpeza feita no service. |
| Normalização | `service/FornecedorService.java:53` | `replaceAll("\\D", "")` apaga as letras em vez de tirar só a máscara. |
| Validação | `service/CnpjUtils.java:29` | `Character.getNumericValue('A')` dá 10, mas a regra oficial é ASCII − 48, que dá 17. O dígito verificador sai errado para qualquer CNPJ com letra. |
| Conversão | `FornecedorService.java:57` | `Long.parseLong` lança exceção com letras. |
| Domínio | `domain/Fornecedor.java:19`, `FornecedorRepository.java:9` | `Long cnpj` |
| Banco | `db/migration/V1__criar_fornecedor.sql:3` | `cnpj BIGINT` |
| Saída | `CnpjUtils.java:20-21` | `formatar(Long)` usa `%014d` |
| Integração | `integracao/ConsultaCadastralRequest.java:3` | O CNPJ vai como número no JSON. É preciso combinar a mudança para string com o dono do serviço de consulta. |
| Exportação | `export/FornecedorExportador.java:20` | Completa com zeros a partir de um `Long`. Deveria gravar os 14 caracteres. |
| Testes | `CnpjFixtures`, `CnpjUtilsTest`, `FornecedorApiTest` | Só usam CNPJ numérico, por isso o problema passa sem ser notado. |

O script de auditoria da skill encontrou **17 itens de risco ALTO, 2 MÉDIO e 3 BAIXO**. Conferi cada um no código e são reais.

**O que a correção envolve:**
- Usar `String` em todas as camadas.
- Validar com `[0-9A-Z]{12}[0-9]{2}` depois de tirar a máscara (`[./-]`) e passar para maiúsculas.
- Trocar o `CnpjUtils` pelo algoritmo de referência da skill (`.claude/skills/cnpj-alfanumerico/referencias/CnpjAlfanumerico.java`).
- Criar uma **nova** migration V2 que converta `BIGINT` para `VARCHAR(14)` com `LPAD(..., 14, '0')`. Sem isso, `191` vira `"191"` e perde os zeros à esquerda. A V1 não deve ser editada.
- Alinhar o contrato JSON com o serviço de consulta cadastral.
- Escrever testes com `12ABC34501DE35`, letras minúsculas, dígito verificador errado e letra no lugar do dígito verificador.

## 2. Outros problemas para produção

- **Banco:** a aplicação usa H2 em memória (`application.yml:3`), então todos os dados se perdem quando ela reinicia. Falta configurar um banco real com credenciais vindas de variáveis de ambiente.
- **Segurança:** não há autenticação nem autorização. Qualquer pessoa pode criar, alterar, apagar e exportar fornecedores.
- **Integração:**
  - A URL está fixa em `localhost:9090`.
  - O `RestClient` não tem timeout.
  - Uma falha no serviço externo aparece para o usuário como erro 500 genérico.
- **Operação:** não há Actuator nem health check, e nada está preparado para métricas ou logs.

## Próximos passos

Recomendo começar pelo CNPJ: todo cadastro de empresa aberta depois de julho de 2026 falha hoje. Posso fazer essa correção se você quiser. Antes, preciso saber se o serviço de consulta cadastral já aceita o CNPJ como string.

Observações:
- Não rodei a suíte de testes. Ela passaria de qualquer forma, porque só usa CNPJs numéricos.
- O script de auditoria criou o arquivo `relatorio-cnpj.md` na raiz do projeto. Apague-o se não for usar.
