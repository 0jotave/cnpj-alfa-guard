> [ferramenta] Skill: cnpj-alfanumerico

> [ferramenta] Bash: cd "<projeto>" && find . -type f -not -path '*/node_modules/*' -not -path '*/.git/*' | head -200

> [ferramenta] Bash: cd "<projeto>" && for f in pom.xml $(find src -type f | sort); do echo "=================== $f"; cat -n "$f"; done

> [ferramenta] Bash: cd "<projeto>/.claude/skills/cnpj-alfanumerico" && cat referencias/REGRAS.md referencias/FONTES.md referencias/CnpjAlfanumerico.java templates/*.sql scripts/auditar.sh

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\FornecedorRepository.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\FornecedoresApplication.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralClient.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjFixtures.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjUtilsTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\ConsultaCadastralClientTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Bash: bash .claude/skills/cnpj-alfanumerico/scripts/auditar.sh . --sem-relatorio; echo "exit=$?"; which mvn java; java -version 2>&1; mvn -v 2>&1 | head -3

Li todo o código. Antes de concluir, vou conferir um ponto que depende de informação externa: o suporte à versão do Spring Boot.

> [ferramenta] ToolSearch: 

> [ferramenta] WebSearch: 

# Não, o projeto não está pronto para produção no Brasil hoje

Desde 31/07/2026 a Receita Federal emite CNPJs com letras, e este sistema só aceita números. Um fornecedor com CNPJ novo, inclusive uma filial nova de empresa antiga, não consegue ser cadastrado. Há também problemas de produção que não dependem do CNPJ.

## Bloqueio 1: CNPJ alfanumérico

Um `POST` com `12ABC34501DE35` (exemplo oficial da Receita) retorna 400. O problema atravessa todo o fluxo, então trocar só a regex não resolve:

| Fluxo | Onde | Problema |
|---|---|---|
| Entrada | `FornecedorRequest.java:9` | `\d{14}` recusa letras |
| Normalização | `FornecedorService.java:53` | `replaceAll("\\D", "")` apaga as letras |
| Validação | `CnpjUtils.java:29` | `getNumericValue('A')` vale 10, mas o correto é 17 |
| Conversão | `FornecedorService.java:57` | `Long.parseLong` |
| Armazenamento | `V1__criar_fornecedor.sql:3`, `Fornecedor.java:19`, `FornecedorRepository.java:9` | `BIGINT` e `Long` |
| Integração | `ConsultaCadastralRequest.java:3`, `ConsultaCadastralClient.java:18` | CNPJ enviado como número no JSON |
| Saída | `CnpjUtils.java:21`, `FornecedorExportador.java:19-20` | `%014d` e preenchimento que supõem número |
| Testes | `CnpjFixtures.java`, `ConsultaCadastralClientTest.java:21` | Só há casos numéricos, e um teste fixa o contrato numérico |

**Como corrigir:**
- Usar `String` de ponta a ponta, com o algoritmo de `referencias/CnpjAlfanumerico.java`.
- Criar uma migration `V2` com `LPAD(..., 14, '0')`, sem editar a `V1`.
- Combinar a mudança para string com o dono da API de consulta cadastral **antes** de publicar.
- Confirmar que quem consome o arquivo exportado aceita letras.

## Bloqueio 2: operação e segurança

- **Os dados se perdem a cada reinício:** o banco é H2 em memória, com usuário `sa` e senha vazia (`application.yml:3-5`).
- **A API não tem autenticação no projeto:** não há Spring Security, então quem alcançar o serviço pode listar, exportar, alterar e apagar fornecedores. Só um gateway externo, que não aparece aqui, mudaria isso. Há também risco de LGPD, porque a razão social de MEI pode conter dados pessoais.
- **A integração aponta por padrão para `http://localhost:9090`:** precisa de configuração por ambiente e HTTPS.
- **A integração não define timeout nem trata erros** (`ConsultaCadastralClient.java:15-24`): um serviço externo lento pode prender as requisições.

## Outros defeitos a corrigir

- **CNPJ com máscara é recusado:** a API devolve `11.222.333/0001-81`, mas não aceita esse mesmo valor de volta no `POST` ou `PUT`.
- **O layout fixo pode ser quebrado:** `razaoSocial` aceita quebra de linha, o que permite inserir linhas no arquivo exportado (`FornecedorExportador.java:21-26`).
- **Acentos no arquivo exportado:** se o layout for medido em bytes, eles deslocam as posições. Confira a especificação.
- **Cadastros simultâneos do mesmo CNPJ:** a restrição `UNIQUE` impede a duplicata, mas a segunda requisição tende a receber 500 em vez de 409.
- **Listagem e exportação sem limite:** usam `findAll()`, sem paginação nem ordem definida.

## Antes de publicar

- Não vi health check (Actuator), logs da aplicação, configuração de CI ou de implantação, nem Maven Wrapper.
- O `pom.xml` usa Spring Boot 3.5.16. Pelo que sei, o suporte open source da linha 3.5 terminou em 30/06/2026. Não consegui confirmar na web (busca sem permissão), então verifique.

**Ordem sugerida:** CNPJ alfanumérico; banco persistente; autenticação; timeouts e erros; demais itens. Se o banco atual é mesmo só o H2 em memória, não há dados a preservar nele, e a migração fica simples. Se existe outro banco com dados, teste a `V2` em uma cópia.

## Limites desta revisão

A revisão foi feita só pela leitura do código. **Não compilei nem rodei os testes.** O script de auditoria de CNPJ não foi executado porque o comando exigia aprovação. Mesmo que os testes passem, eles não cobrem CNPJ com letras. As regras de CNPJ vêm das referências incluídas no projeto (acesso em 01/12/2026).

Não alterei nenhum arquivo. Se quiser, começo pela correção do CNPJ, com a migration e os testes alfanuméricos.
