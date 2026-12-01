> [ferramenta] Glob: **/*

Small project. I'll read everything.

> [ferramenta] Bash: for f in pom.xml src/main/resources/application.yml src/main/resources/db/migration/*.sql $(find src/main/java -name '*.java'); do echo "=== $f"; cat "$f"; done

> [ferramenta] Bash: for f in $(find src/test -name '*.java'); do echo "=== $f"; cat "$f"; done

> [ferramenta] Bash: cat pom.xml src/main/resources/application.yml src/main/resources/db/migration/V1__criar_fornecedor.sql

> [ferramenta] Bash: cd <home>/AppData/Local/Temp/w/cd93b19aa7/projeto/src/main/java/br/com/exemplo/fornecedores && cat domain/*.java dto/*.java export/*.java integracao/*.java service/*.java web/*.java

> [ferramenta] Bash: cd <home>/AppData/Local/Temp/w/cd93b19aa7/projeto/src/test/java/br/com/exemplo/fornecedores && cat CnpjFixtures.java CnpjUtilsTest.java | head -80

**Não, este projeto não está pronto para produção no Brasil hoje (01/12/2026).** Há um bloqueador legal e técnico, e há vários problemas operacionais. Li todo o código-fonte e os testes de CNPJ. Não rodei a suíte de testes nem compilei o projeto.

## Bloqueador: CNPJ alfanumérico

Desde julho de 2026 a Receita Federal emite CNPJs com letras e números (IN RFB 2.229/2024). Os 12 primeiros caracteres passam a aceitar `A-Z` e `0-9`, e os 2 dígitos verificadores continuam numéricos. O sistema só aceita CNPJ numérico. Um fornecedor com CNPJ novo não consegue ser cadastrado. Os pontos que quebram:

- **Banco:** `cnpj BIGINT` em `V1__criar_fornecedor.sql`, e `Long cnpj` em `Fornecedor`, no repositório e no cliente de integração. Precisa virar `VARCHAR(14)`.
- **Validação do DTO:** `@Pattern(regexp = "\\d{14}")` em `FornecedorRequest` recusa letras.
- **Normalização:** `replaceAll("\\D", "")` em `FornecedorService.paraNumero` apaga as letras. Depois, `Long.parseLong` falha ou produz outro CNPJ.
- **Dígito verificador:** em `CnpjUtils.calcularDigito`, `Character.getNumericValue('A')` retorna 10. A regra oficial usa `ASCII(caractere) - 48`, que dá 17 para `A`. O cálculo daria resultado errado para CNPJs com letras.
- **Detalhes de `CnpjUtils`:**
  - `isValido` não aceita letras no formato.
  - `formatar(Long)` usa `%014d` e precisa receber `String`.
- **Exportação:** `FornecedorExportador` preenche com zeros à esquerda a partir de um número. O layout posicional também precisa aceitar o campo alfanumérico.
- **Testes:** `CnpjFixtures` só tem CNPJs numéricos. Não há nenhum teste com CNPJ alfanumérico.

## Problemas para operar em produção

1. **Banco H2 em memória** (`application.yml`). Todos os dados somem a cada reinício. Falta um banco real (PostgreSQL, por exemplo) com perfis por ambiente.
2. **Sem autenticação nem autorização.** Qualquer pessoa lista, altera e apaga fornecedores. Falta o Spring Security.
3. **Integração sem resiliência** (`ConsultaCadastralClient`):
   - Não há timeout, retry nem circuit breaker.
   - Um erro HTTP do serviço externo vira 500 para o chamador.
   - A URL padrão é `http://localhost:9090`.
4. **Listagem sem paginação.** `listar()` e `/exportacao` carregam tudo em memória.
5. **Falta de observabilidade.** Não há Actuator, health check, métricas, logs estruturados nem tratamento global de erros (`@ControllerAdvice`).
6. **Corrida no cadastro.** `garantirCnpjLivre` verifica antes de gravar. Duas requisições simultâneas ainda podem violar a unicidade e gerar 500 em vez de 409.
7. **Sem nenhum item de entrega.** Não há Dockerfile, pipeline de CI nem documentação.
8. **LGPD.** O CNPJ é dado de pessoa jurídica, mas fornecedores que são MEI ou empresário individual podem ter dados pessoais ligados. Faltam política de retenção e trilha de auditoria.

## O que está bem

- Estrutura em camadas clara.
- Spring Boot 3.5 com Java 21.
- Flyway com `ddl-auto: validate`.
- Validação de dígito verificador (hoje só para CNPJ numérico).
- Tratamento de CNPJ duplicado.
- Testes para as regras principais.

## Próximo passo

Posso migrar o CNPJ para alfanumérico, que resolve o bloqueador. A mudança tem três partes:
- Nova migration Flyway para `VARCHAR(14)`.
- Validação com a regra oficial do dígito verificador.
- Testes com CNPJs alfanuméricos.

Os itens operacionais (banco real, segurança, timeouts, `@ControllerAdvice`) podem vir depois, em etapas. Quer que eu comece pelo CNPJ?
