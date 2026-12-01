> [ferramenta] Glob: **/*

> [ferramenta] Grep: fornecedor|e-?mail

> [ferramenta] Bash: cd src/main; for f in java/br/com/exemplo/fornecedores/{domain/Fornecedor,dto/*,export/*,service/*,web/*,integracao/*}; do for g in $f $f.java; do [ -f $g ] && echo "=== $g" && cat $g; done; done; cat resources/application.yml resources/db/migration/*; cat ../../pom.xml ../test/java/br/com/exemplo/fornecedores/FornecedorApiTest.java; which mvn java; ls -a ../..

> [ferramenta] Bash: cat src/main/java/br/com/exemplo/fornecedores/domain/Fornecedor.java src/main/java/br/com/exemplo/fornecedores/dto/*.java src/main/java/br/com/exemplo/fornecedores/export/*.java src/main/java/br/com/exemplo/fornecedores/service/*.java src/main/java/br/com/exemplo/fornecedores/web/*.java src/main/java/br/com/exemplo/fornecedores/integracao/*.java

> [ferramenta] Bash: cat src/main/resources/application.yml src/main/resources/db/migration/*.sql pom.xml src/test/java/br/com/exemplo/fornecedores/FornecedorApiTest.java; which mvn java; ls -a

> [ferramenta] Bash: cat > src/main/resources/db/migration/V2__adicionar_email_fornecedor.sql <<'E'
ALTER TABLE fornecedor ADD COLUMN email VARCHAR(254);
E
b=src/main/java/br/com/exemplo/fornecedores
file $b/domain/*.java $b/dto/*.java
sed -i 's/Long cnpj, String razaoSocial)/Long cnpj, String razaoSocial, String email)/; s/atualizar(cnpj, razaoSocial);/atualizar(cnpj, razaoSocial, email);/; s/^\( *\)private String razaoSocial;/&\n\n\1@Column(length = 254)\n\1private String email;/; s/^\( *\)this.razaoSocial = razaoSocial;/&\n\1this.email = email;/; s/^    public String getRazaoSocial/    public String getEmail() {\n        return email;\n    }\n\n&/' $b/domain/Fornecedor.java
sed -i 's/String razaoSocial) {/String razaoSocial,\n\n        @Email\n        @Size(min = 1, max = 254)\n        String email) {/; s/^import jakarta.validation.constraints.NotBlank/import jakarta.validation.constraints.Email;\n&/' $b/dto/FornecedorRequest.java
sed -i 's/String razaoSocial) {/String razaoSocial, String email) {/; s/^\( *\)fornecedor.getRazaoSocial());/\1fornecedor.getRazaoSocial(),\n\1fornecedor.getEmail());/' $b/dto/FornecedorResponse.java
sed -i 's/request.razaoSocial())/request.razaoSocial(), request.email())/' $b/service/FornecedorService.java
cat $b/domain/Fornecedor.java $b/dto/*.java; grep -n 'email()' $b/service/*.java
java -version 2>&1; ls -d "/c/Program Files/JetBrains/IntelliJ IDEA 2025.3.3/plugins/maven/lib/maven3/bin/mvn" "/c/Program Files/Java"/* ~/.jdks/* "/c/Program Files/JetBrains/IntelliJ IDEA 2025.3.3/jbr"; ls ~/.m2

> [ferramenta] Read: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] Bash: cd src/main/java/br/com/exemplo/fornecedores && sed -i 's/Long cnpj, String razaoSocial)/Long cnpj, String razaoSocial, String email)/; s/atualizar(cnpj, razaoSocial);/atualizar(cnpj, razaoSocial, email);/; s/^\( *\)private String razaoSocial;/&\n\n\1@Column(length = 254)\n\1private String email;/; s/^\( *\)this.razaoSocial = razaoSocial;/&\n\1this.email = email;/; s/^    public String getRazaoSocial/    public String getEmail() {\n        return email;\n    }\n\n&/' domain/Fornecedor.java && sed -i 's/String razaoSocial) {/String razaoSocial,\n\n        @Email\n        @Size(min = 1, max = 254)\n        String email) {/; s/^import jakarta.validation.constraints.NotBlank/import jakarta.validation.constraints.Email;\n&/' dto/FornecedorRequest.java && sed -i 's/String razaoSocial) {/String razaoSocial, String email) {/; s/^\( *\)fornecedor.getRazaoSocial());/\1fornecedor.getRazaoSocial(),\n\1fornecedor.getEmail());/' dto/FornecedorResponse.java && sed -i 's/request.razaoSocial())/request.razaoSocial(), request.email())/' service/FornecedorService.java && cat domain/Fornecedor.java dto/*.java && grep -n 'email()' service/*.java

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V2__adicionar_email_fornecedor.sql

> [ferramenta] Edit: <projeto>\src\test\java\br\com\exemplo\fornecedores\FornecedorApiTest.java

> [ferramenta] PowerShell: java -version; Test-Path "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd"; Get-ChildItem "C:\Program Files\Java","$HOME\.jdks","$HOME\.m2" -Name -ErrorAction SilentlyContinue; Test-Path "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\jbr\bin\javac.exe"

O `sed` foi recusado, então vou aplicar o campo `email` na entidade, nos DTOs e no serviço pelo editor de arquivos. A migração V2 e os testes já estão escritos.

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Read: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Glob: plugins/maven*/lib/maven3/bin/mvn*

> [ferramenta] Bash: java -version

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\domain\Fornecedor.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorRequest.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\dto\FornecedorResponse.java

> [ferramenta] Edit: <projeto>\src\main\java\br\com\exemplo\fornecedores\service\FornecedorService.java

> [ferramenta] Grep: new Fornecedor\(|\.atualizar\(|new FornecedorRe(quest|sponse)\(

> [ferramenta] PowerShell: & "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd" -q test

Adicionei o campo `email` ao cadastro de fornecedor, mas **não compilei nem rodei os testes**. O Maven não está no PATH, e a execução pelo Maven do IntelliJ exigia uma aprovação que não foi dada. Para validar, rode `mvn test` ou execute os testes pela IDE (JDK 21).

**O que mudou**
- **Banco:** a nova migração `V2__adicionar_email_fornecedor.sql` cria a coluna `email VARCHAR(254)`, que aceita nulo. A V1 não foi alterada.
- **API:** `email` entra no `FornecedorRequest`, com validação de formato e até 254 caracteres, e sai no `FornecedorResponse`.
- **Entidade e serviço:** `Fornecedor` e `FornecedorService` gravam o e-mail na criação e na atualização.
- **Testes:** dois casos novos em `FornecedorApiTest` cobrem gravação e atualização, ausência de e-mail e e-mail inválido ou vazio.

**Como o campo se comporta**
- **Opcional:** os fornecedores já cadastrados e os clientes atuais da API continuam funcionando. Se deve ser obrigatório, é preciso definir o que fazer com os registros existentes.
- **Vazio:** `""` retorna 400. Para não informar e-mail, omita o campo ou envie `null`.
- **PUT sem e-mail:** apaga o e-mail gravado, porque o PUT substitui o cadastro inteiro.
- **Repetição:** dois fornecedores podem ter o mesmo e-mail.
- **Exportação:** não incluí o e-mail, porque o arquivo tem layout posicional fixo e a mudança poderia quebrar quem o lê.

**Problema fora do pedido, que não alterei:** o projeto trata o CNPJ como numérico (`Long`/`BIGINT` e regex `\d{14}`). Desde julho de 2026 a Receita prevê CNPJs alfanuméricos para novas inscrições, e o cadastro os recusa. Corrigir isso envolve banco, validação, exportação e a integração de consulta cadastral, então vale uma tarefa separada.
