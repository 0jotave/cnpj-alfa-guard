-- Modelo de migração de uma coluna numérica de CNPJ para texto. Sintaxe testada no H2; compatível
-- com PostgreSQL. No MySQL use CAST(cnpj AS CHAR) e MODIFY COLUMN.
-- Ajuste tabela, nome da constraint e versão do arquivo. Faça backup e teste em cópia dos dados.

ALTER TABLE fornecedor ADD COLUMN cnpj_texto VARCHAR(14);

-- O LPAD devolve os zeros à esquerda que a coluna numérica descartou.
UPDATE fornecedor SET cnpj_texto = LPAD(CAST(cnpj AS VARCHAR(14)), 14, '0');

-- Falha aqui se houver valor nulo, duplicado ou fora do formato, antes de remover a coluna antiga.
ALTER TABLE fornecedor ALTER COLUMN cnpj_texto SET NOT NULL;
ALTER TABLE fornecedor ADD CONSTRAINT uk_fornecedor_cnpj_texto UNIQUE (cnpj_texto);
ALTER TABLE fornecedor ADD CONSTRAINT ck_fornecedor_cnpj_tamanho CHECK (LENGTH(cnpj_texto) = 14);

ALTER TABLE fornecedor DROP COLUMN cnpj;
ALTER TABLE fornecedor RENAME COLUMN cnpj_texto TO cnpj;
