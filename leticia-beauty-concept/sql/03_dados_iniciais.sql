-- =============================================================
-- Letícia Beauty Concept - 3) Dados iniciais (perfil PostgreSQL)
-- No H2 (padrão) o próprio sistema cadastra estes dados na 1ª execução.
-- Categorias de produtos e serviços comuns. Edite à vontade.
-- =============================================================
INSERT INTO categoria (nome) VALUES
    ('Cremes'), ('Hidratantes'), ('Protetores solares'), ('Séruns'),
    ('Limpeza facial'), ('Máscaras faciais'), ('Maquiagem'), ('Cosméticos em geral')
ON CONFLICT (nome) DO NOTHING;

INSERT INTO servico (nome, descricao, valor, duracao_minutos, ativo) VALUES
    ('Limpeza de pele',        'Limpeza profunda com extração e máscara calmante', 150.00, 90, TRUE),
    ('Design de sobrancelhas', 'Design com pinça e linha',                           45.00, 30, TRUE),
    ('Hidratação facial',      'Hidratação com ativos e massagem facial',             120.00, 60, TRUE),
    ('Massagem relaxante',     'Massagem corporal com óleos essenciais',               130.00, 60, TRUE),
    ('Depilação',              'Depilação com cera (por região)',                      60.00, 30, TRUE);

INSERT INTO pessoa (tipo, nome, cpf, telefone, especialidade, ativo) VALUES
    ('PROFISSIONAL', 'Letícia', '00000000191', '', 'Esteticista e Cosmetóloga', TRUE);
-- Troque o nome/CPF/telefone acima pelos dados reais no menu Agendamentos > Profissionais.
