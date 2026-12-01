> [ferramenta] Bash: ls -la

> [ferramenta] Bash: find . -type f -name "*.java" -o -name "pom.xml" -o -name "build.gradle" | head -20

Vejo que o projeto está vazio. Vou criar uma estrutura completa com entidade JPA e migration Flyway para uma tabela de empresas.

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\com\exemplo\entity\Empresa.java

> [ferramenta] Write: <projeto>\src\main\resources\db\migration\V1__Create_Empresas_Table.sql

> [ferramenta] Write: <projeto>\src\main\resources\application.yml

> [ferramenta] Write: <projeto>\src\main\java\com\exemplo\repository\EmpresaRepository.java

> [ferramenta] Write: <projeto>\README.md

Pronto! Criei uma estrutura completa de projeto Spring Boot com JPA e Flyway:

## 📁 O que foi criado:

### 1. **Entidade JPA** (`Empresa.java`)
- CNPJ único e obrigatório
- Razão social e nome fantasia
- Campos de endereço (rua, cidade, estado, CEP)
- Status ativo/inativo
- Timestamps automáticos (criação e atualização)
- Anotações `@PrePersist` e `@PreUpdate` para auto-preenchimento

### 2. **Migration Flyway** (`V1__Create_Empresas_Table.sql`)
- Tabela `empresas` com todos os campos
- CNPJ como campo único
- Índices em CNPJ, razão social, status e data de criação
- Charset UTF-8 para acentuação
- Comentários descritivos em cada coluna

### 3. **Repository** (`EmpresaRepository.java`)
- Busca por CNPJ
- Filtro por status (ativo/inativo)
- Busca por razão social

### 4. **Configuração**
- `pom.xml` com Spring Boot, JPA, Flyway e MySQL
- `application.yml` com settings do banco de dados
- README com documentação e exemplos de uso

**Próxima etapa**: Configure o banco de dados MySQL e atualize as credenciais em `application.yml` antes de executar o projeto.
