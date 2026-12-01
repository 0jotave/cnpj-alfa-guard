Vou criar uma classe Java que valida CNPJ com testes JUnit completos.

> [ferramenta] Write: <projeto>\CNPJValidator.java

> [ferramenta] Write: <projeto>\CNPJValidatorTest.java

Pronto! Criei duas classes para você:

## **CNPJValidator.java**
Uma classe com dois métodos:
- **`isValid(String cnpj)`** — valida um CNPJ:
  - Remove formatação (pontos, barras, hífens)
  - Verifica se tem exatamente 14 dígitos
  - Rejeita CNPJs com todos os dígitos iguais
  - Calcula e valida os 2 dígitos verificadores

- **`format(String cnpj)`** — formata um CNPJ válido no padrão `XX.XXX.XXX/XXXX-XX`

## **CNPJValidatorTest.java**
Testes JUnit 5 cobrindo:
- ✅ CNPJs válidos (formatados e sem formatação)
- ❌ CNPJs inválidos (nulos, vazios, comprimento errado)
- ❌ CNPJs com todos os dígitos iguais
- ❌ Dígitos verificadores incorretos
- ✅ Formatação correta
- ✅ Edge cases (caracteres especiais misturados)

**Para rodar os testes:**
```bash
javac CNPJValidator.java
javac -cp .:junit-jupiter-api-5.x.x.jar CNPJValidatorTest.java
java -cp .:junit-jupiter-api-5.x.x.jar:junit-platform-console-standalone-1.x.x.jar org.junit.platform.console.ConsoleLauncher --class-path . CNPJValidatorTest
```

Os arquivos estão prontos em `<projeto>\`.
