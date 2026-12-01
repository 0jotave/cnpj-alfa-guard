# CNPJ Validator

Validador de CNPJ em Java com testes JUnit.

## Funcionalidades

A classe `CnpjValidator` valida números de CNPJ seguindo as regras:
- Verifica se contém exatamente 14 dígitos
- Remove formatação automaticamente (pontos, barras, hífens)
- Valida os dígitos verificadores (posições 12 e 13)
- Rejeita CNPJs com todos os dígitos iguais
- Aceita CNPJs com ou sem formatação

## Estrutura do Projeto

```
projeto/
├── pom.xml
├── src/
│   ├── main/java/com/example/
│   │   └── CnpjValidator.java
│   └── test/java/com/example/
│       └── CnpjValidatorTest.java
└── README.md
```

## Uso

### Exemplo de Código

```java
import com.example.CnpjValidator;

// CNPJ com formatação
boolean isValid1 = CnpjValidator.isValid("11.222.333/0001-81");  // true

// CNPJ sem formatação
boolean isValid2 = CnpjValidator.isValid("11222333000181");       // true

// CNPJ inválido
boolean isValid3 = CnpjValidator.isValid("11222333000180");       // false

// Null
boolean isValid4 = CnpjValidator.isValid(null);                  // false
```

## Requisitos

- Java 11+
- Maven 3.6+

## Executar Testes

```bash
mvn clean test
```

## CNPJs Válidos para Teste

- `11.222.333/0001-81` ou `11222333000181`
- `34.028.316/0001-07` ou `34028316000107`

## Testes Inclusos

A classe `CnpjValidatorTest` contém 17 testes que cobrem:
- CNPJs válidos com e sem formatação
- CNPJs com dígitos verificadores inválidos
- CNPJs com todos os dígitos iguais
- CNPJs com tamanho incorreto
- Null e strings vazias
- Caracteres especiais e letras
