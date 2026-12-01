CREATE TABLE empresas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cnpj VARCHAR(14) NOT NULL UNIQUE COMMENT 'CNPJ da empresa sem formatação',
    razao_social VARCHAR(255) NOT NULL COMMENT 'Razão social da empresa',
    nome_fantasia VARCHAR(255) NOT NULL COMMENT 'Nome fantasia da empresa',
    endereco VARCHAR(255) COMMENT 'Endereço completo',
    cidade VARCHAR(100) COMMENT 'Cidade',
    estado VARCHAR(2) COMMENT 'Unidade federativa (UF)',
    cep VARCHAR(10) COMMENT 'CEP da empresa',
    ativo TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'Status da empresa (1=ativo, 0=inativo)',
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Data de criação do registro',
    data_atualizacao TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT 'Data da última atualização',
    INDEX idx_cnpj (cnpj),
    INDEX idx_razao_social (razao_social),
    INDEX idx_ativo (ativo),
    INDEX idx_data_criacao (data_criacao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Tabela de empresas';
