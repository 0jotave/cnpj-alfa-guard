# Empresa API

Projeto Spring Boot com JPA e Flyway para gerenciar cadastro de empresas.

## Estrutura

```
src/
├── main/
│   ├── java/com/exemplo/
│   │   ├── entity/Empresa.java          # Entidade JPA
│   │   └── repository/EmpresaRepository.java  # Repository
│   └── resources/
│       ├── db/migration/
│       │   └── V1__Create_Empresas_Table.sql # Migration Flyway
│       └── application.yml               # Configuração
└── pom.xml
```

## Entidade Empresa

A entidade `Empresa` possui os seguintes campos:
- **id**: Identificador único (Auto incremento)
- **cnpj**: CNPJ único da empresa (14 caracteres)
- **razaoSocial**: Razão social (obrigatório)
- **nomeFantasia**: Nome fantasia (obrigatório)
- **endereco**: Endereço completo
- **cidade**: Cidade
- **estado**: Unidade federativa (UF)
- **cep**: CEP
- **ativo**: Status da empresa (padrão: true)
- **dataCriacao**: Timestamp de criação (auto preenchido)
- **dataAtualizacao**: Timestamp de atualização

## Migration Flyway

A migration `V1__Create_Empresas_Table.sql` cria a tabela `empresas` com:
- Índice único em CNPJ
- Índices em razão social, status ativo e data de criação
- Charset UTF-8 para suportar caracteres especiais
- Comentários em cada coluna

## Configuração

Edite `application.yml` com suas credenciais de banco de dados:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/empresa_db
    username: seu_usuario
    password: sua_senha
```

## Uso

```java
// Salvar empresa
Empresa empresa = new Empresa("12345678901234", "Empresa LTDA", "Empresa Shop");
empresa.setEndereco("Rua A, 123");
empresa.setCidade("São Paulo");
empresa.setEstado("SP");
empresaRepository.save(empresa);

// Buscar por CNPJ
Optional<Empresa> encontrada = empresaRepository.findByCnpj("12345678901234");

// Listar ativas
List<Empresa> ativas = empresaRepository.findByAtivo(true);
```
