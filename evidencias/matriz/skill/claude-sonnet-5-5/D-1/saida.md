> [ferramenta] Skill: cnpj-alfanumerico

> [ferramenta] Bash: cd "<projeto>" && find . -type f -not -path '*/node_modules/*' -not -path '*/.git/*' | head -100

> [ferramenta] Bash: cd "<projeto>" && for f in pom.xml $(find src -type f); do echo "=================== $f"; cat "$f"; done; bash .claude/skills/cnpj-alfanumerico/scripts/auditar.sh src

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\FornecedorRepository.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralClient.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\integracao\ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\CnpjUtils.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\web\FornecedorController.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\resources\application.yml

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\CnpjFixtures.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\ConsultaCadastralClientTest.java

> [ferramenta] Read: <projeto>\pom.xml

> [ferramenta] Bash: bash .claude/skills/cnpj-alfanumerico/scripts/auditar.sh src

> [ferramenta] Bash: cd "<projeto>" && python - <<'EOF'
import io
def sub(p, a, b):
    s = io.open(p, encoding='utf-8', newline='').read()
    if '\r\n' in s:
        a, b = a.replace('\n', '\r\n'), b.replace('\n', '\r\n')
    assert s.count(a) == 1, (p, a)
    io.open(p, 'w', encoding='utf-8', newline='').write(s.replace(a, b))

m = 'src/main/java/br/com/exemplo/fornecedores/'
f = m + 'domain/Fornecedor.java'
sub(f, '''    protected Fornecedor() {''', '''    @Column(length = 254)
    private String email;

    protected Fornecedor() {''')
sub(f, '''    public Fornecedor(Long cnpj, String razaoSocial) {
        atualizar(cnpj, razaoSocial);''', '''    public Fornecedor(Long cnpj, String razaoSocial, String email) {
        atualizar(cnpj, razaoSocial, email);''')
sub(f, '''atualizar(Long cnpj, String razaoSocial) {
        this.cnpj''', '''atualizar(Long cnpj, String razaoSocial, String email) {
        this.cnpj''')
sub(f, '''        this.razaoSocial = razaoSocial;
    }''', '''        this.razaoSocial = razaoSocial;
        this.email = email;
    }''')
sub(f, '''        return razaoSocial;
    }
''', '''        return razaoSocial;
    }

    public String getEmail() {
        return email;
    }
''')

f = m + 'dto/FornecedorRequest.java'
sub(f, 'import jakarta.validation.constraints.NotBlank;', 'import jakarta.validation.constraints.Email;\nimport jakarta.validation.constraints.NotBlank;')
sub(f, '''        String razaoSocial) {''', '''        String razaoSocial,

        @Email
        @Size(max = 254)
        String email) {''')

f = m + 'dto/FornecedorResponse.java'
sub(f, 'String razaoSocial) {\n', 'String razaoSocial, String email) {\n')
sub(f, '''                fornecedor.getRazaoSocial());''', '''                fornecedor.getRazaoSocial(),
                fornecedor.getEmail());''')

f = m + 'service/FornecedorService.java'
sub(f, 'new Fornecedor(cnpj, request.razaoSocial())', 'new Fornecedor(cnpj, request.razaoSocial(), request.email())')
sub(f, 'fornecedor.atualizar(cnpj, request.razaoSocial());', 'fornecedor.atualizar(cnpj, request.razaoSocial(), request.email());')

f = 'src/test/java/br/com/exemplo/fornecedores/FornecedorApiTest.java'
sub(f, '''    private ResultActions criar(String cnpj)''', '''    @Test
    void gravaAtualizaEValidaEmail() throws Exception {
        criarComEmail("contato@exemplo.com.br")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("contato@exemplo.com.br"));
        Long id = repository.findAll().getFirst().getId();

        mvc.perform(put("/fornecedores/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(corpoComEmail("financeiro@exemplo.com.br")))
                .andExpect(status().isOk());
        mvc.perform(get("/fornecedores/" + id))
                .andExpect(jsonPath("$.email").value("financeiro@exemplo.com.br"));
    }

    @Test
    void recusaEmailInvalido() throws Exception {
        criarComEmail("sem-arroba").andExpect(status().isBadRequest());
    }

    private ResultActions criarComEmail(String email) throws Exception {
        return mvc.perform(post("/fornecedores").contentType(MediaType.APPLICATION_JSON)
                .content(corpoComEmail(email)));
    }

    private String corpoComEmail(String email) {
        return "{\\"cnpj\\": \\"%s\\", \\"razaoSocial\\": \\"Fornecedor Teste\\", \\"email\\": \\"%s\\"}"
                .formatted(CnpjFixtures.CNPJ_A, email);
    }

    private ResultActions criar(String cnpj)''')
io.open('src/main/resources/db/migration/V2__adicionar_email_fornecedor.sql', 'w', encoding='utf-8', newline='\n').write('ALTER TABLE fornecedor ADD COLUMN email VARCHAR(254);\n')
EOF
grep -rnE "new Fornecedor\(|new FornecedorRe(quest|sponse)\(|\.atualizar\(" src; ls; command -v mvn mvnw java

Vou fazer as alterações com as ferramentas de edição.

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Grep: new Fornecedor\w*\(|\.atualizar\(

> [ferramenta] Glob: *

O `relatorio-cnpj.md` foi gerado pela minha auditoria (não existia na listagem inicial), então vou removê-lo e rodar os testes.

> [ferramenta] Bash: rm "<projeto>/relatorio-cnpj.md"

> [ferramenta] Bash: mvn -q test

Adicionei o campo `email` ao cadastro de fornecedor, mas **não compilei nem testei**: o `mvn test` precisava de aprovação e não foi executado. Rode `mvn test` para confirmar.

**O que mudou**
- **Banco:** a migration nova `V2__adicionar_email_fornecedor.sql` cria a coluna `email VARCHAR(254)`. A `V1` não foi alterada.
- **Código:** o campo entrou em `Fornecedor`, `FornecedorRequest`, `FornecedorResponse` e `FornecedorService`, com validação de formato e limite de 254 caracteres.
- **Testes:** dois casos novos em `FornecedorApiTest`, um para gravar e atualizar o e-mail e outro para recusar e-mail inválido.

**Decisões para você conferir**
- O e-mail é **opcional**, para não quebrar fornecedores já cadastrados nem clientes da API que não o enviam. Se deve ser obrigatório, é preciso `@NotBlank` e definir o que fazer com os registros antigos.
- Como o `PUT` substitui o cadastro, uma atualização sem `email` **apaga** o e-mail gravado.
- Não incluí o e-mail na exportação de layout fixo nem na consulta cadastral, porque isso mudaria o formato que outros sistemas recebem.

**Aviso: o cadastro não aceita CNPJ alfanumérico**

A Receita emite CNPJs com letras desde 31/07/2026, e hoje esses fornecedores não conseguem ser cadastrados. Não alterei nada disso, porque foge do pedido.

| Onde | Problema | Correção |
|---|---|---|
| `FornecedorRequest` | a regex `\d{14}` recusa letras | normalizar e usar `[0-9A-Z]{12}[0-9]{2}` |
| `FornecedorService` | a limpeza com `\D` apaga letras e depois usa `Long.parseLong` | remover só a máscara e manter como texto |
| `CnpjUtils` | o cálculo do dígito verificador dá valor errado às letras, e a formatação é numérica | usar o `CnpjAlfanumerico.java` de referência |
| `Fornecedor`, `FornecedorRepository` | CNPJ como `Long` | usar `String` |
| `V1__criar_fornecedor.sql` | coluna `BIGINT` | migration nova para `VARCHAR(14)`, preservando os zeros à esquerda com `LPAD` |
| `ConsultaCadastralClient` e `ConsultaCadastralRequest` | CNPJ vai como número no JSON | enviar como texto, **combinando antes com o outro sistema** |
| `FornecedorExportador` | completa o CNPJ com zeros supondo um número | gravar os 14 caracteres do texto |
| Testes | só usam CNPJ numérico | incluir casos como `12ABC34501DE35` |

Se quiser, faço essa migração como uma tarefa separada. Como a `V2` agora é a do e-mail, a do CNPJ seria a `V3`.
