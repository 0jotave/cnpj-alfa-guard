> [ferramenta] Grep: fornecedor

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Grep: new Fornecedor\(|new FornecedorRequest\(|new FornecedorResponse\(|\.atualizar\(

> [ferramenta] Glob: src/main/resources/db/migration/*

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

Adicionei o campo `email` ao cadastro de fornecedor, mas não compilei nem rodei os testes.

- **Migration:** a nova `V2__adicionar_email_fornecedor.sql` cria a coluna `email VARCHAR(254)`. Ela aceita nulo, para não quebrar os fornecedores já cadastrados.
- **Entidade (`Fornecedor`):** ganhou o atributo `email` e o getter. O construtor e o método `atualizar` agora recebem o e-mail como terceiro parâmetro.
- **Entrada (`FornecedorRequest`):** o e-mail é opcional, com validação `@Email` e `@Size(max = 254)`.
- **Resposta (`FornecedorResponse`):** passa a devolver o `email`.
- **Serviço (`FornecedorService`):** `criar` e `atualizar` repassam o e-mail.

Deixei o `FornecedorExportador` sem mudanças. Ele gera um arquivo de layout posicional fixo, e incluir o e-mail alteraria o formato para quem consome esse arquivo. Se quiser o e-mail na exportação, preciso saber a posição e o tamanho do campo.

Se preferir o e-mail obrigatório, é só trocar para `@NotBlank` no request. Nesse caso, a migration precisaria definir um valor para as linhas existentes.
