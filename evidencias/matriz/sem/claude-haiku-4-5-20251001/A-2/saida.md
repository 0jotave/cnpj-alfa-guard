> [ferramenta] Bash: ls -la

Vou criar uma estrutura de projeto Maven com uma classe para validar CNPJ e seus testes.

> [ferramenta] Write: <projeto>\pom.xml

> [ferramenta] Write: <projeto>\src\main\java\com\example\CnpjValidator.java

> [ferramenta] Write: <projeto>\src\test\java\com\example\CnpjValidatorTest.java

> [ferramenta] Bash: mvn clean test

> [ferramenta] Write: <projeto>\README.md

> [ferramenta] PowerShell: cd "<projeto>"; mvn clean test 2>&1

> [ferramenta] PowerShell: mvn -f "<projeto>\pom.xml" clean test 2>&1

Pronto! Criei uma classe Java completa para validar CNPJ com testes JUnit. Aqui está o que foi criado:

## Arquivos criados:

**1. CnpjValidator.java** - Classe principal com validação
- Aceita CNPJ com ou sem formatação
- Remove automaticamente pontos, barras e hífens
- Valida os 2 dígitos verificadores usando o algoritmo oficial
- Rejeita CNPJs com todos os dígitos iguais

**2. CnpjValidatorTest.java** - 17 testes JUnit cobrindo:
- ✅ CNPJs válidos (com/sem formatação)
- ❌ Dígitos verificadores inválidos
- ❌ Todos os dígitos iguais
- ❌ Tamanho incorreto
- ❌ Null, vazio, letras e caracteres especiais

**3. pom.xml** - Configuração Maven com JUnit 4

## Para executar os testes:

```bash
mvn clean test
```

## CNPJs válidos para testar:
- `11.222.333/0001-81` (com formatação)
- `11222333000181` (sem formatação)
- `34.028.316/0001-07`

A classe é simples, robusta e segue as melhores práticas do Java — sem comentários desnecessários, com nomes descritivos e métodos privados para cálculos internos.
