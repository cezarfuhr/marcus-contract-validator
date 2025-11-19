-- V2__create_audit_logs_table.sql
-- Criação da tabela de logs de auditoria

CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    validation_id VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    request_body TEXT,
    response_status VARCHAR(20),
    trace_id VARCHAR(100)
);

-- Índices para otimizar consultas
CREATE INDEX idx_audit_validation_id ON audit_logs(validation_id);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp DESC);
CREATE INDEX idx_audit_action ON audit_logs(action);
CREATE INDEX idx_audit_ip_address ON audit_logs(ip_address);
CREATE INDEX idx_audit_trace_id ON audit_logs(trace_id);

-- Comentários
COMMENT ON TABLE audit_logs IS 'Logs de auditoria para rastreabilidade e compliance';
COMMENT ON COLUMN audit_logs.validation_id IS 'ID da validação relacionada';
COMMENT ON COLUMN audit_logs.action IS 'Ação executada (ex: CONTRACT_VALIDATION)';
COMMENT ON COLUMN audit_logs.ip_address IS 'Endereço IP do cliente';
COMMENT ON COLUMN audit_logs.user_agent IS 'User agent do navegador/cliente';
COMMENT ON COLUMN audit_logs.request_body IS 'Corpo da requisição (JSON)';
COMMENT ON COLUMN audit_logs.response_status IS 'Status da resposta';
COMMENT ON COLUMN audit_logs.trace_id IS 'ID de rastreamento para correlação de logs';
