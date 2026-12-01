> [ferramenta] Glob: **/*

> [ferramenta] Grep: fornecedor|e-?mail

> [ferramenta] Bash: cd src; cat ../pom.xml main/resources/application.yml main/resources/db/migration/* ; cd main/java/br/com/exemplo/fornecedores; tail -n +1 domain/*.java dto/*.java export/*.java integracao/*.java service/*.java web/*.java; cd -; cat test/java/br/com/exemplo/fornecedores/*Api*.java; ls -la ..; file -k $(find . -name '*.java' -o -name '*.sql'); which mvn java

> [ferramenta] Bash: cat pom.xml src/main/resources/application.yml src/main/resources/db/migration/V1__criar_fornecedor.sql; tail -n +1 src/main/java/br/com/exemplo/fornecedores/*/*.java; cat src/test/java/br/com/exemplo/fornecedores/FornecedorApiTest.java; ls -la; which mvn java

> [ferramenta] Bash: tail -n +1 src/main/java/br/com/exemplo/fornecedores/{export,integracao,service}/*.java

> [ferramenta] Bash: java -version 2>&1; ls "/c/Program Files/Java" ~/.jdks ~/.m2 "/c/Program Files/JetBrains/IntelliJ IDEA 2025.3.3/plugins/maven/lib/maven3/bin" 2>&1; grep -c $'\r' src/main/java/br/com/exemplo/fornecedores/domain/Fornecedor.java; docker images 2>&1 | head

> [ferramenta] Bash: cd src/main/java/br/com/exemplo/fornecedores && tail -n +1 export/*.java integracao/*.java service/*.java

> [ferramenta] PowerShell: Get-ChildItem "C:\Program Files\Java","$HOME\.jdks","$HOME\.m2","C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin","C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\jbr\bin\java*" | Select-Object -ExpandProperty FullName

Já li o código. Vou adicionar o e-mail como campo opcional (migration V2, entidade, DTOs, serviço e testes), sem mexer no layout fixo da exportação.

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Grep: new Fornecedor(Request|Response)?\(

> [ferramenta] PowerShell: Get-ChildItem "C:\Program Files\Java"; Get-ChildItem "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin"; Get-ChildItem "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\jbr\bin\javac.exe"; Get-ChildItem "<home>\.jdks"; Get-ChildItem "<home>\.m2"

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] PowerShell: java -version; Get-Command mvn, javac, docker -ErrorAction SilentlyContinue

> [ferramenta] Bash: "/c/Program Files/JetBrains/IntelliJ IDEA 2025.3.3/plugins/maven/lib/maven3/bin/mvn" -q test

Adicionei o campo `email` ao cadastro de fornecedor, mas **não compilei nem rodei os testes**. O `mvn` não está no PATH, e o uso do Maven do IntelliJ dependia de uma aprovação que não foi dada. Para validar, rode `mvn test` ou execute os testes pelo IntelliJ.

**O que mudou**
- **Banco:** a nova migration `V2__adicionar_email_fornecedor.sql` cria a coluna `email VARCHAR(254)`, que aceita nulo. A V1 não foi alterada.
- **Entidade e serviço:** `Fornecedor` e `FornecedorService` gravam o e-mail na criação e na atualização.
- **API:** o campo entra em `FornecedorRequest`, com validação de formato e limite de 254 caracteres, e é devolvido em `FornecedorResponse`.
- **Testes:** `FornecedorApiTest` agora cobre criação e atualização com e-mail, e a recusa de e-mail inválido ou vazio.

**Como o campo se comporta**
- **Opcional:** os fornecedores já cadastrados e os clientes atuais da API continuam válidos. E-mail vazio (`""`) retorna 400; para não informar, omita o campo ou envie `null`.
- **Sem unicidade:** dois fornecedores podem ter o mesmo e-mail.
- **PUT:** a atualização substitui o cadastro inteiro, então um PUT sem `email` apaga o valor salvo.
- **Exportação:** não incluí o e-mail no arquivo, porque o layout é de posições fixas e mudá-lo poderia quebrar quem o consome.

**CNPJ alfanumérico:** notei um problema fora do pedido, que não alterei. O projeto trata o CNPJ como número (`Long`, `BIGINT` e `\d{14}`), então recusa os CNPJs alfanuméricos, emitidos pela Receita desde julho de 2026. Corrigir isso envolve banco, validação, exportação e a integração de consulta cadastral, e convém tratar em uma tarefa separada.
