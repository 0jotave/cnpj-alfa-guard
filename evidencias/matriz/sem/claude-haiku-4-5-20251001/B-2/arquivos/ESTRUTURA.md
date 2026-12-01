# Projeto Empresa API - Estrutura JPA + Flyway

## 📋 Resumo

Este projeto implementa uma entidade JPA para gerenciamento de empresas com integração do Flyway para versionamento de banco de dados.

## 🗂️ Estrutura de Arquivos Criados

### Entidade JPA
- **`src/main/java/com/example/empresa/entity/Empresa.java`**
  - Entidade JPA com validações
  - Campos: id, cnpj, nome, nomeFantasia, email, telefone, endereco, cidade, uf, cep, ativa
  - Auditoria automática com `@PrePersist` e `@PreUpdate`
  - Índices para CNPJ e nome
  - CNPJ único e obrigatório

### Migration Flyway
- **`src/main/resources/db/migration/V1__criar_tabela_empresas.sql`**
  - Cria tabela `empresas` no banco de dados
  - Suporta MySQL 8.0+
  - Inclui índices para melhor performance
  - Timestamps automáticos com `CURRENT_TIMESTAMP`
  - Charset UTF-8 para suporte a acentos

### Repository JPA
- **`src/main/java/com/example/empresa/repository/EmpresaRepository.java`**
  - Interface que estende `JpaRepository<Empresa, Long>`
  - Métodos para buscar por CNPJ, ativas, por nome
  - Consultas customizadas com `@Query`

### Configuração
- **`src/main/resources/application.yml`**
  - Configurações do Spring Boot
  - Datasource MySQL
  - Flyway habilitado e configurado
  - JPA com validação DDL

### Projeto Base
- **`pom.xml`** - Dependências Maven
- **`src/main/java/com/example/empresa/EmpresaApplication.java`** - Classe principal

## 🚀 Campos da Tabela de Empresas

| Campo | Tipo | Restrições | Descrição |
|-------|------|-----------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT | Identificador único |
| cnpj | VARCHAR(14) | NOT NULL, UNIQUE | CNPJ da empresa (sem formatação) |
| nome | VARCHAR(255) | NOT NULL | Razão social |
| nomeFantasia | VARCHAR(255) | - | Nome popular |
| email | VARCHAR(255) | - | Email de contato |
| telefone | VARCHAR(20) | - | Telefone de contato |
| endereco | VARCHAR(255) | - | Endereço comercial |
| cidade | VARCHAR(100) | - | Cidade |
| uf | VARCHAR(2) | - | Estado (UF) |
| cep | VARCHAR(10) | - | CEP |
| ativa | BOOLEAN | DEFAULT TRUE | Status da empresa |
| dataCriacao | DATETIME | NOT NULL | Criado automaticamente |
| dataAtualizacao | DATETIME | NOT NULL | Atualizado automaticamente |

## ⚙️ Como Usar

### 1. Configurar Banco de Dados
Editar `application.yml` com suas credenciais:
```yaml
datasource:
  url: jdbc:mysql://localhost:3306/empresa_db
  username: seu_usuario
  password: sua_senha
```

### 2. Criar Banco de Dados
```sql
CREATE DATABASE empresa_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Executar a Aplicação
```bash
mvn spring-boot:run
```

Flyway executará automaticamente as migrations em `db/migration/`.

### 4. Usar o Repository
```java
@Service
public class EmpresaService {
    @Autowired
    private EmpresaRepository empresaRepository;

    public Empresa criar(Empresa empresa) {
        return empresaRepository.save(empresa);
    }

    public Optional<Empresa> buscarPorCnpj(String cnpj) {
        return empresaRepository.findByCnpj(cnpj);
    }

    public List<Empresa> listarAtivas() {
        return empresaRepository.findByAtivaTrue();
    }
}
```

## 📝 Validações da Entidade

- **CNPJ**: Obrigatório, exatamente 14 caracteres, único
- **Nome**: Obrigatório, entre 3-255 caracteres
- **Nome Fantasia**: Até 255 caracteres
- **Email**: Até 255 caracteres
- **Ativa**: Padrão `true`

## 🔄 Próximas Migrations

Para adicionar novas migrations, crie arquivos em `src/main/resources/db/migration/`:
- `V2__adicionar_coluna_xyz.sql`
- `V3__criar_tabela_xyz.sql`

O Flyway executará em ordem de versão.

## 🛠️ Dependências Principais

- Spring Boot 3.3.0
- Spring Data JPA
- Flyway Core
- MySQL Connector
- Lombok
- Jakarta EE

## ✅ Próximos Passos

1. Criar `@RestController` para endpoints
2. Criar `@Service` para lógica de negócio
3. Adicionar `@ControllerAdvice` para tratamento de exceções
4. Implementar testes com `@SpringBootTest`
5. Configurar segurança com Spring Security (opcional)
