> [ferramenta] Glob: **/*

> [ferramenta] Grep: fornecedor|supplier|vendor

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\main\resources\db\migration\V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\export\FornecedorExportador.java

> [ferramenta] Grep: new Fornecedor\(|FornecedorRequest\(|FornecedorResponse\(|\.atualizar\(

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

Adicionei o campo `email` ao cadastro de fornecedor. Não compilei nem rodei os testes.

- **Banco:** criei `V2__adicionar_email_fornecedor.sql`, que acrescenta a coluna `email VARCHAR(254)` como opcional. Fiz uma nova migration em vez de alterar a V1, para não quebrar bancos que já a aplicaram.
- **Entidade:** `Fornecedor` ganhou o atributo `email`, o getter, e o construtor e o `atualizar` passaram a receber o e-mail.
- **Entrada:** `FornecedorRequest` aceita `email`, validado com `@Email` e `@Size(max = 254)`.
- **Saída:** `FornecedorResponse` devolve `email`.
- **Serviço:** `FornecedorService` repassa o e-mail na criação e na atualização.

- **Campo opcional:** deixei o e-mail opcional, porque os registros existentes não têm e-mail e os testes atuais provavelmente enviam o JSON sem ele. Se quiser obrigatório, é só pôr `@NotBlank` no request. Nesse caso, a migration precisaria de um valor para as linhas antigas.
- **Exportador:** não alterei o `FornecedorExportador`. Ele gera um layout de largura fixa que um sistema externo provavelmente consome, e incluir o e-mail mudaria esse formato. Se o e-mail também precisar ir no arquivo, me diga a posição e o tamanho do campo.
