CREATE TABLE empresa (
    id            BIGSERIAL PRIMARY KEY,
    cnpj          VARCHAR(14)  NOT NULL,
    razao_social  VARCHAR(255) NOT NULL,
    nome_fantasia VARCHAR(255),
    email         VARCHAR(255),
    telefone      VARCHAR(20),
    ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_empresa_cnpj UNIQUE (cnpj),
    CONSTRAINT ck_empresa_cnpj_formato CHECK (cnpj ~ '^[0-9]{14}$')
);
