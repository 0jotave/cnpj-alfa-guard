> [ferramenta] Bash: ls -la

Vou criar uma classe Java para validação de CNPJ com testes JUnit. Vou estruturar o projeto com Maven.

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\com\cnpj\CNPJValidator.java

> [ferramenta] Write: <projeto>\src\test\java\com\cnpj\CNPJValidatorTest.java

Agora vou executar os testes para verificar se tudo funciona:

> [ferramenta] Bash: mvn test

> [ferramenta] PowerShell: cd "<projeto>"; mvn test

> [ferramenta] PowerShell: mvn -f "<projeto>\pom.xml" test

Criei uma classe Java completa para validar CNPJ com testes JUnit. Aqui está o resumo:

## 📋 Estrutura do Projeto

```
projeto/
├── pom.xml
├── src/
│   ├── main/java/com/cnpj/
│   │   └── CNPJValidator.java
│   └── test/java/com/cnpj/
│       └── CNPJValidatorTest.java
```

## 🔍 Classe CNPJValidator

A classe implementa:
- **`isValid(String cnpj)`** - Valida um CNPJ com as seguintes regras:
  - Aceita CNPJ com ou sem formatação (11.222.333/0001-81 ou 11222333000181)
  - Verifica se tem exatamente 14 dígitos
  - Rejeita sequências repetidas (11111111111111, etc.)
  - Valida os dígitos verificadores usando o algoritmo correto

## ✅ Testes JUnit

A classe `CNPJValidatorTest` contém 18 testes cobrindo:
- ✓ CNPJs válidos
- ✓ CNPJs com formatação
- ✓ CNPJs inválidos (tamanho errado, dígitos incorretos)
- ✓ Sequências repetidas (todos zeros, uns, etc.)
- ✓ Valores nulos e vazios
- ✓ Entrada com caracteres especiais/letras

## 🚀 Como executar

```bash
# Compile o projeto
mvn compile

# Execute os testes
mvn test

# Compile com testes
mvn clean install
```

Os testes usam CNPJs válidos reais (11.222.333/0001-81 e 11.444.777/0001-61) para garantir a precisão do algoritmo de validação.
