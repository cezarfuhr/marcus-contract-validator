-- V1__create_validations_table.sql
-- Criação da tabela de validações

CREATE TABLE validations (
    id BIGSERIAL PRIMARY KEY,
    validation_id VARCHAR(50) NOT NULL UNIQUE,
    schema_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    error_count INTEGER NOT NULL DEFAULT 0,
    warning_count INTEGER NOT NULL DEFAULT 0,
    fields_validated INTEGER,
    validation_time_ms BIGINT,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),
    cache_hit BOOLEAN DEFAULT FALSE,
    errors TEXT,
    warnings TEXT,
    CONSTRAINT validations_status_check CHECK (status IN ('VALID', 'INVALID'))
);

-- Índices para otimizar consultas
CREATE INDEX idx_schema_type ON validations(schema_type);
CREATE INDEX idx_status ON validations(status);
CREATE INDEX idx_timestamp ON validations(timestamp DESC);
CREATE INDEX idx_schema_type_status ON validations(schema_type, status);

-- Comentários
COMMENT ON TABLE validations IS 'Armazena histórico de validações de contratos Open Finance';
COMMENT ON COLUMN validations.validation_id IS 'Identificador único da validação';
COMMENT ON COLUMN validations.schema_type IS 'Tipo de schema validado (PIX_PAYMENT_V2, ACCOUNT_V2, etc)';
COMMENT ON COLUMN validations.status IS 'Status da validação (VALID ou INVALID)';
COMMENT ON COLUMN validations.error_count IS 'Quantidade de erros encontrados';
COMMENT ON COLUMN validations.warning_count IS 'Quantidade de avisos gerados';
COMMENT ON COLUMN validations.fields_validated IS 'Número de campos validados';
COMMENT ON COLUMN validations.validation_time_ms IS 'Tempo de validação em milissegundos';
COMMENT ON COLUMN validations.ip_address IS 'Endereço IP do cliente';
COMMENT ON COLUMN validations.cache_hit IS 'Indica se o schema foi obtido do cache';
COMMENT ON COLUMN validations.errors IS 'JSON com detalhes dos erros';
COMMENT ON COLUMN validations.warnings IS 'JSON com detalhes dos avisos';
