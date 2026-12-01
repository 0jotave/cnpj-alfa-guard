# Empresa API

API REST para gestão de empresas com integração JPA e Flyway.

## Estrutura do Projeto

```
projeto/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/exemplo/
│   │   │       ├── EmpresaApplication.java
│   │   │       └── empresa/
│   │   │           ├── controller/
│   │   │           │   └── EmpresaController.java
│   │   │           ├── domain/
│   │   │           │   └── Empresa.java
│   │   │           ├── dto/
│   │   │           │   └── EmpresaDTO.java
│   │   │           ├── repository/
│   │   │           │   └── EmpresaRepository.java
│   │   │           └── service/
│   │   │               └── EmpresaService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   │           └── V1__criar_tabela_empresas.sql
│   └── test/
└── pom.xml
```

## Configuração

### Banco de Dados

A aplicação utiliza MySQL 8.0+. Configure as credenciais no arquivo `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/empresa_db?useSSL=false&serverTimezone=UTC
    username: root
    password: password
```

### Dependências Principais

- Spring Boot 3.3.0
- Spring Data JPA
- Flyway
- MySQL Connector
- Lombok

## Entidade Empresa

A entidade `Empresa` possui os seguintes campos:

| Campo | Tipo | Obrigatório | Observações |
|-------|------|-------------|-------------|
| id | BIGINT | Sim | Chave primária |
| cnpj | VARCHAR(14) | Sim | Único, obrigatório |
| razaoSocial | VARCHAR(255) | Sim | - |
| nomeFantasia | VARCHAR(255) | Sim | - |
| email | VARCHAR(255) | Não | - |
| telefone | VARCHAR(20) | Não | - |
| endereco | VARCHAR(255) | Não | - |
| numero | VARCHAR(10) | Não | - |
| complemento | VARCHAR(100) | Não | - |
| bairro | VARCHAR(100) | Não | - |
| cidade | VARCHAR(100) | Não | - |
| estado | VARCHAR(2) | Não | - |
| cep | VARCHAR(10) | Não | - |
| ativa | BOOLEAN | Sim | Padrão: true |
| dataCriacao | DATETIME | Sim | Auto-preenchido |
| dataAtualizacao | DATETIME | Sim | Auto-preenchido |

## Migration Flyway

A migration `V1__criar_tabela_empresas.sql` cria a tabela com:
- Chave primária auto-incremento
- Restrição única em CNPJ
- Índices em campos de busca (cnpj, razao_social, ativa)
- Timestamps automáticos

## Endpoints da API

### Criar Empresa
```
POST /api/empresas
Content-Type: application/json

{
  "cnpj": "12345678901234",
  "razaoSocial": "Empresa LTDA",
  "nomeFantasia": "Empresa",
  "email": "contato@empresa.com",
  "telefone": "1133334444",
  "cidade": "São Paulo",
  "estado": "SP"
}
```

### Buscar por ID
```
GET /api/empresas/{id}
```

### Buscar por CNPJ
```
GET /api/empresas/cnpj/{cnpj}
```

### Listar Todas
```
GET /api/empresas
```

### Listar Ativas
```
GET /api/empresas/ativas
```

### Buscar por Razão Social
```
GET /api/empresas/buscar?razaoSocial={termo}
```

### Atualizar
```
PUT /api/empresas/{id}
Content-Type: application/json
```

### Desativar
```
PUT /api/empresas/{id}/desativar
```

### Ativar
```
PUT /api/empresas/{id}/ativar
```

## Como Executar

1. Crie o banco de dados:
```bash
mysql -u root -p
CREATE DATABASE empresa_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;
```

2. Execute o Maven:
```bash
mvn clean install
mvn spring-boot:run
```

3. A API estará disponível em `http://localhost:8080/api`

## Notas Importantes

- A entidade utiliza `@PrePersist` e `@PreUpdate` para gerenciar timestamps
- O Flyway gerencia o versionamento do banco de dados automaticamente
- Todas as migrations devem seguir o padrão `V<versão>__<descricao>.sql`
- O CNPJ é único e obrigatório para cada empresa
