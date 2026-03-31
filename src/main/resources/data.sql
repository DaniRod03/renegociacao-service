-- Dados de exemplo para desenvolvimento e testes manuais
-- Executado automaticamente pelo Spring Boot ao iniciar com H2

INSERT INTO dividas (id, cliente_id, valor_original, valor_atualizado, data_vencimento, status, criado_em) VALUES
    ('div-001', 'cli-123', 5000.00, 5800.00, DATEADD('DAY', -60, CURRENT_DATE), 'ATIVA', CURRENT_TIMESTAMP),
    ('div-002', 'cli-123', 12000.00, 15200.00, DATEADD('DAY', -200, CURRENT_DATE), 'ATIVA', CURRENT_TIMESTAMP),
    ('div-003', 'cli-456', 3000.00, 4100.00, DATEADD('DAY', -400, CURRENT_DATE), 'NEGATIVADA', CURRENT_TIMESTAMP),
    ('div-004', 'cli-789', 8000.00, 11500.00, DATEADD('DAY', -900, CURRENT_DATE), 'ATIVA', CURRENT_TIMESTAMP),
    ('div-005', 'cli-789', 2500.00, 2500.00, DATEADD('DAY', -30, CURRENT_DATE), 'RENEGOCIADA', CURRENT_TIMESTAMP);
