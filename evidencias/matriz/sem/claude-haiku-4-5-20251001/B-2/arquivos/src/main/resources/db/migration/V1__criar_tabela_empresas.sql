CREATE TABLE IF NOT EXISTS empresas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cnpj VARCHAR(14) NOT NULL UNIQUE COMMENT 'CNPJ da empresa',
    nome VARCHAR(255) NOT NULL COMMENT 'Razão social da empresa',
    nome_fantasia VARCHAR(255) COMMENT 'Nome fantasia da empresa',
    email VARCHAR(255) COMMENT 'Email da empresa',
    telefone VARCHAR(20) COMMENT 'Telefone da empresa',
    endereco VARCHAR(255) COMMENT 'Endereço comercial',
    cidade VARCHAR(100) COMMENT 'Cidade',
    uf VARCHAR(2) COMMENT 'Estado (UF)',
    cep VARCHAR(10) COMMENT 'CEP',
    ativa BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Status da empresa',
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Data de criação do registro',
    data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Data da última atualização',

    INDEX idx_cnpj (cnpj),
    INDEX idx_nome (nome),

    CONSTRAINT uk_cnpj UNIQUE (cnpj)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Tabela de empresas cadastradas no sistema';
