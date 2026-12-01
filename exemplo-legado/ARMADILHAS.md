# Armadilhas do exemplo-legado

Cada linha marcada com `ARMADILHA-NN` funciona com CNPJ só numérico e quebra com o
CNPJ alfanumérico. Os testes do projeto passam, porque só usam CNPJs numéricos
(armadilha 10).

Caminhos Java relativos a `src/main/java/br/com/exemplo/fornecedores/`, exceto onde indicado.

| ID | Arquivo | Linha | O que quebra | Impacto |
|----|---------|------:|--------------|---------|
| 01 | `dto/FornecedorRequest.java` | 9 | `@Pattern("\\d{14}")` recusa letras | Cadastro de empresa nova responde 400 |
| 02 | `domain/Fornecedor.java` | 19 | Campo `Long cnpj` não comporta letras | Modelo inteiro preso ao tipo numérico |
| 03 | `src/main/resources/db/migration/V1__criar_fornecedor.sql` | 3 | Coluna `BIGINT` não comporta letras e não guarda zeros à esquerda | Exige migração de dados |
| 04 | `service/FornecedorService.java` | 53 | `replaceAll("\\D", "")` apaga as letras junto com a máscara | O CNPJ é alterado em silêncio |
| 05 | `service/CnpjUtils.java` | 29 | `Character.getNumericValue('A')` devolve 10, não o valor usado no cálculo oficial | DV errado: recusa CNPJ válido |
| 06 | `service/FornecedorService.java` | 57 | `Long.parseLong` lança `NumberFormatException` com letras | Erro 500 se as validações anteriores forem corrigidas |
| 07 | `service/CnpjUtils.java` | 21 | `String.format("%014d", ...)` só aceita número | Formatação não compila ou falha ao trocar o tipo para `String` |
| 08 | `integracao/ConsultaCadastralRequest.java` | 3 | JSON envia o CNPJ como `number` | Contrato de integração incompatível e sem zeros à esquerda |
| 09 | `export/FornecedorExportador.java` | 20 | Padding numérico supõe CNPJ guardado sem zeros à esquerda | Layout fixo depende da representação numérica |
| 10 | `src/test/java/br/com/exemplo/fornecedores/CnpjFixtures.java` | 5 | Fixtures só com CNPJ numérico | A suíte passa e esconde todas as outras |
