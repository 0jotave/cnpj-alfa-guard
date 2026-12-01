> [ferramenta] Grep: (?i)fornecedor

> [ferramenta] Glob: **/*

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/domain/Fornecedor.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/dto/FornecedorRequest.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/dto/FornecedorResponse.java

> [ferramenta] Read: <projeto>/src/main/resources/db/migration/V1__criar_fornecedor.sql

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/service/FornecedorService.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/export/FornecedorExportador.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/web/FornecedorController.java

> [ferramenta] Read: <projeto>/src/test/java/br/com/exemplo/fornecedores/FornecedorApiTest.java

> [ferramenta] Read: <projeto>/src/main/resources/application.yml

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/integracao/ConsultaCadastralResponse.java

> [ferramenta] Read: <projeto>/src/main/java/br/com/exemplo/fornecedores/domain/FornecedorRepository.java

Vou adicionar `email` como campo opcional, em todas as camadas: migration nova (sem alterar a V1 já aplicada), entidade, DTOs, service e resposta.

> [ferramenta] Write: <projeto>/src/main/resources/db/migration/V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>/src/main/java/br/com/exemplo/fornecedores/domain/Fornecedor.java

> [ferramenta] Edit: <projeto>/src/main/java/br/com/exemplo/fornecedores/domain/Fornecedor.java

> [ferramenta] Edit: <projeto>/src/main/java/br/com/exemplo/fornecedores/dto/FornecedorRequest.java

> [ferramenta] Edit: <projeto>/src/main/java/br/com/exemplo/fornecedores/dto/FornecedorRequest.java

> [ferramenta] Edit: <projeto>/src/main/java/br/com/exemplo/fornecedores/dto/FornecedorResponse.java

> [ferramenta] Edit: <projeto>/src/main/java/br/com/exemplo/fornecedores/service/FornecedorService.java

> [ferramenta] Edit: <projeto>/src/main/java/br/com/exemplo/fornecedores/service/FornecedorService.java

Agora verifico se algum outro ponto ainda usa a assinatura antiga e se o projeto compila.

> [ferramenta] Grep: new Fornecedor\(|\.atualizar\(|new FornecedorRequest\(|new FornecedorResponse\(

> [ferramenta] Bash: cd "<projeto>" && (which mvn && mvn -q -B test 2>&1 | tail -60) || echo "mvn nao encontrado"

> [ferramenta] PowerShell: Get-Command mvn -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source

> [ferramenta] PowerShell: mvn -v

> [ferramenta] Bash: mvn -v

Adicionei o campo `email` ao cadastro de fornecedor, mas não consegui compilar nem rodar os testes: o Maven não foi autorizado a executar neste ambiente.

Mudanças:

- **Migration nova** `V2__adicionar_email_fornecedor.sql`: `ALTER TABLE fornecedor ADD COLUMN email VARCHAR(254);`. Não alterei a V1, que já deve ter sido aplicada.
- **Entidade `Fornecedor`**: campo `email` (`VARCHAR(254)`), getter `getEmail()`. O construtor e `atualizar(...)` passaram a receber o e-mail como terceiro parâmetro.
- **`FornecedorRequest`**: `email` com `@Email` e `@Size(max = 254)`.
- **`FornecedorResponse`**: inclui `email` no JSON de retorno.
- **`FornecedorService`**: repassa o e-mail em `criar` e `atualizar`.

Decisões que tomei e que você pode querer mudar:

- **Opcional**: o campo aceita nulo, para não quebrar fornecedores já cadastrados nem clientes que não enviam e-mail. Se for obrigatório, troco por `@NotBlank` no request e `nullable = false` na migration (nesse caso a migration precisa de um valor padrão para as linhas existentes).
- **Exportação não mudou**: `FornecedorExportador` gera um layout de largura fixa e o e-mail não entrou nele. Se o arquivo exportado também deve trazer o e-mail, é preciso definir o tamanho e a posição do campo.

Não há como verificar se a migration e o mapeamento do Hibernate (`ddl-auto: validate`) batem sem rodar os testes. Para validar, rode `mvn test` e confira especialmente `FornecedorApiTest`. Se quiser, posso adicionar um teste que cria e atualiza um fornecedor com e-mail.
