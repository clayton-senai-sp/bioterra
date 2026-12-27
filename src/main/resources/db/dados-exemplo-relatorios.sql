-- Massa complementar para demonstração dos painéis e relatórios do BioTerra.
-- A carga é idempotente: pode ser executada novamente sem duplicar os registros.

START TRANSACTION;

INSERT INTO empreendimentos
    (nome, responsavel_nome, responsavel_email, responsavel_telefone, endereco, area_verde_m2, ativo)
SELECT 'Residencial Jardim das Águas', 'Ana Paula Ribeiro', 'ana.ribeiro@jardimaguas.com.br',
       '(11) 98821-4501', 'Av. das Palmeiras, 850 - Jardim Primavera', 4850.00, b'1'
WHERE NOT EXISTS (SELECT 1 FROM empreendimentos WHERE nome = 'Residencial Jardim das Águas');

INSERT INTO empreendimentos
    (nome, responsavel_nome, responsavel_email, responsavel_telefone, endereco, area_verde_m2, ativo)
SELECT 'Parque Empresarial Horizonte', 'Ricardo Nascimento', 'ricardo@horizonteempresarial.com.br',
       '(11) 97740-1180', 'Rod. Industrial, km 12 - Distrito Empresarial', 7200.00, b'1'
WHERE NOT EXISTS (SELECT 1 FROM empreendimentos WHERE nome = 'Parque Empresarial Horizonte');

INSERT INTO empreendimentos
    (nome, responsavel_nome, responsavel_email, responsavel_telefone, endereco, area_verde_m2, ativo)
SELECT 'Condomínio Bosque Vivo', 'Juliana Martins', 'juliana.martins@bosquevivo.com.br',
       '(11) 96618-7732', 'Rua Ipê Amarelo, 240 - Vila Verde', 3650.00, b'1'
WHERE NOT EXISTS (SELECT 1 FROM empreendimentos WHERE nome = 'Condomínio Bosque Vivo');

SET @emp_jardim = (SELECT id FROM empreendimentos WHERE nome = 'Residencial Jardim das Águas' ORDER BY id LIMIT 1);
SET @emp_horizonte = (SELECT id FROM empreendimentos WHERE nome = 'Parque Empresarial Horizonte' ORDER BY id LIMIT 1);
SET @emp_bosque = (SELECT id FROM empreendimentos WHERE nome = 'Condomínio Bosque Vivo' ORDER BY id LIMIT 1);

INSERT INTO contratos (empreendimento_id, numero, inicio, fim, servicos_previstos, situacao)
SELECT @emp_jardim, 'BT-2026-002', '2026-03-01', '2027-02-28',
       'Manutenção de jardins, poda, adubação, irrigação e controle de plantas invasoras.', 'ATIVO'
WHERE NOT EXISTS (SELECT 1 FROM contratos WHERE numero = 'BT-2026-002');

INSERT INTO contratos (empreendimento_id, numero, inicio, fim, servicos_previstos, situacao)
SELECT @emp_horizonte, 'BT-2026-003', '2026-05-01', '2027-04-30',
       'Conservação de áreas verdes, roçada, limpeza e manutenção preventiva do sistema de irrigação.', 'ATIVO'
WHERE NOT EXISTS (SELECT 1 FROM contratos WHERE numero = 'BT-2026-003');

INSERT INTO contratos (empreendimento_id, numero, inicio, fim, servicos_previstos, situacao)
SELECT @emp_bosque, 'BT-2026-004', '2026-07-01', '2027-06-30',
       'Paisagismo, manutenção dos canteiros, poda de arbustos e reposição de mudas.', 'ATIVO'
WHERE NOT EXISTS (SELECT 1 FROM contratos WHERE numero = 'BT-2026-004');

INSERT INTO contratos (empreendimento_id, numero, inicio, fim, servicos_previstos, situacao)
SELECT @emp_jardim, 'BT-2025-009', '2025-01-01', '2025-12-31',
       'Manutenção anual das áreas comuns e recuperação de jardins.', 'ENCERRADO'
WHERE NOT EXISTS (SELECT 1 FROM contratos WHERE numero = 'BT-2025-009');

INSERT INTO atividades (nome, categoria, descricao_padrao, unidade_padrao, ativo)
SELECT 'Poda de árvores e arbustos', 'Poda', 'Poda de formação e limpeza, com retirada de galhos secos.', 'unidade', b'1'
WHERE NOT EXISTS (SELECT 1 FROM atividades WHERE nome = 'Poda de árvores e arbustos');

INSERT INTO atividades (nome, categoria, descricao_padrao, unidade_padrao, ativo)
SELECT 'Roçada de área verde', 'Conservação', 'Roçada mecanizada e acabamento manual da área verde.', 'm²', b'1'
WHERE NOT EXISTS (SELECT 1 FROM atividades WHERE nome = 'Roçada de área verde');

INSERT INTO atividades (nome, categoria, descricao_padrao, unidade_padrao, ativo)
SELECT 'Adubação de canteiros', 'Jardinagem', 'Aplicação de adubo orgânico nos canteiros e áreas ajardinadas.', 'm²', b'1'
WHERE NOT EXISTS (SELECT 1 FROM atividades WHERE nome = 'Adubação de canteiros');

INSERT INTO atividades (nome, categoria, descricao_padrao, unidade_padrao, ativo)
SELECT 'Manutenção de irrigação', 'Irrigação', 'Inspeção, limpeza e regulagem dos pontos de irrigação.', 'ponto', b'1'
WHERE NOT EXISTS (SELECT 1 FROM atividades WHERE nome = 'Manutenção de irrigação');

INSERT INTO atividades (nome, categoria, descricao_padrao, unidade_padrao, ativo)
SELECT 'Plantio de mudas', 'Paisagismo', 'Preparo do solo e plantio de mudas ornamentais.', 'muda', b'1'
WHERE NOT EXISTS (SELECT 1 FROM atividades WHERE nome = 'Plantio de mudas');

INSERT INTO atividades (nome, categoria, descricao_padrao, unidade_padrao, ativo)
SELECT 'Limpeza de áreas externas', 'Conservação', 'Varrição, recolhimento de folhas e destinação dos resíduos verdes.', 'm²', b'1'
WHERE NOT EXISTS (SELECT 1 FROM atividades WHERE nome = 'Limpeza de áreas externas');

INSERT INTO locais_operacionais (empreendimento_id, codigo, nome, ativo)
SELECT @emp_jardim, 'JDA-PORT', 'Portaria e jardim frontal', b'1'
WHERE NOT EXISTS (SELECT 1 FROM locais_operacionais WHERE empreendimento_id = @emp_jardim AND codigo = 'JDA-PORT');
INSERT INTO locais_operacionais (empreendimento_id, codigo, nome, ativo)
SELECT @emp_jardim, 'JDA-LAZER', 'Área de lazer e piscina', b'1'
WHERE NOT EXISTS (SELECT 1 FROM locais_operacionais WHERE empreendimento_id = @emp_jardim AND codigo = 'JDA-LAZER');
INSERT INTO locais_operacionais (empreendimento_id, codigo, nome, ativo)
SELECT @emp_horizonte, 'PEH-BLOCO-A', 'Jardins do bloco A', b'1'
WHERE NOT EXISTS (SELECT 1 FROM locais_operacionais WHERE empreendimento_id = @emp_horizonte AND codigo = 'PEH-BLOCO-A');
INSERT INTO locais_operacionais (empreendimento_id, codigo, nome, ativo)
SELECT @emp_horizonte, 'PEH-ESTAC', 'Estacionamento principal', b'1'
WHERE NOT EXISTS (SELECT 1 FROM locais_operacionais WHERE empreendimento_id = @emp_horizonte AND codigo = 'PEH-ESTAC');
INSERT INTO locais_operacionais (empreendimento_id, codigo, nome, ativo)
SELECT @emp_bosque, 'CBV-PRACA', 'Praça central', b'1'
WHERE NOT EXISTS (SELECT 1 FROM locais_operacionais WHERE empreendimento_id = @emp_bosque AND codigo = 'CBV-PRACA');
INSERT INTO locais_operacionais (empreendimento_id, codigo, nome, ativo)
SELECT @emp_bosque, 'CBV-TRILHA', 'Trilha e bosque', b'1'
WHERE NOT EXISTS (SELECT 1 FROM locais_operacionais WHERE empreendimento_id = @emp_bosque AND codigo = 'CBV-TRILHA');

-- Os usuários de demonstração recebem a mesma senha do operador já existente.
INSERT INTO usuarios (nome, login, senha_hash, perfil, ativo)
SELECT 'Carla Souza', 'gestora.relatorio', senha_hash, 'GESTORA', b'1'
FROM usuarios WHERE login = 'operador'
  AND NOT EXISTS (SELECT 1 FROM usuarios WHERE login = 'gestora.relatorio')
LIMIT 1;
INSERT INTO usuarios (nome, login, senha_hash, perfil, ativo)
SELECT 'Marina Oliveira', 'marina.operadora', senha_hash, 'OPERADOR', b'1'
FROM usuarios WHERE login = 'operador'
  AND NOT EXISTS (SELECT 1 FROM usuarios WHERE login = 'marina.operadora')
LIMIT 1;
INSERT INTO usuarios (nome, login, senha_hash, perfil, ativo)
SELECT 'João Ferreira', 'joao.operador', senha_hash, 'OPERADOR', b'1'
FROM usuarios WHERE login = 'operador'
  AND NOT EXISTS (SELECT 1 FROM usuarios WHERE login = 'joao.operador')
LIMIT 1;

SET @contrato_jardim = (SELECT id FROM contratos WHERE numero = 'BT-2026-002');
SET @contrato_horizonte = (SELECT id FROM contratos WHERE numero = 'BT-2026-003');
SET @contrato_bosque = (SELECT id FROM contratos WHERE numero = 'BT-2026-004');
SET @contrato_historico = (SELECT id FROM contratos WHERE numero = 'BT-2025-009');
SET @operador_base = (SELECT id FROM usuarios WHERE login = 'operador');
SET @operadora_marina = COALESCE((SELECT id FROM usuarios WHERE login = 'marina.operadora'), @operador_base);
SET @operador_joao = COALESCE((SELECT id FROM usuarios WHERE login = 'joao.operador'), @operador_base);
SET @gestora = COALESCE((SELECT id FROM usuarios WHERE login = 'gestora.relatorio'), (SELECT id FROM usuarios WHERE perfil = 'ADMINISTRADOR' ORDER BY id LIMIT 1));

INSERT IGNORE INTO usuario_contrato (usuario_id, contrato_id) VALUES
(@operador_base, @contrato_jardim), (@operador_base, @contrato_horizonte),
(@operadora_marina, @contrato_jardim), (@operadora_marina, @contrato_bosque),
(@operador_joao, @contrato_horizonte), (@operador_joao, @contrato_bosque);

-- Ordens distribuídas entre julho e outubro de 2026 e uma referência histórica.
INSERT INTO ordens_servico
    (contrato_id, operador_id, data_execucao, aberta_em, finalizada_em, situacao, observacao, revisada_por_id, revisada_em)
SELECT @contrato_historico, @operador_base, '2025-11-18', '2025-11-17 08:10:00', '2025-11-18 16:20:00',
       'APROVADA', '[DADOS-EXEMPLO-RELATORIO:OS01] Recuperação dos canteiros concluída.', @gestora, '2025-11-19 09:00:00'
WHERE NOT EXISTS (SELECT 1 FROM ordens_servico WHERE observacao LIKE '[DADOS-EXEMPLO-RELATORIO:OS01]%');
INSERT INTO ordens_servico
    (contrato_id, operador_id, data_execucao, aberta_em, finalizada_em, situacao, observacao, revisada_por_id, revisada_em)
SELECT nova.contrato_id, nova.operador_id, nova.data_execucao, nova.aberta_em, nova.finalizada_em,
       nova.situacao, nova.observacao, nova.revisada_por_id, nova.revisada_em
FROM (
    SELECT @contrato_jardim contrato_id, @operadora_marina operador_id, DATE('2026-07-06') data_execucao,
           TIMESTAMP('2026-07-06 07:40:00') aberta_em, TIMESTAMP('2026-07-06 15:30:00') finalizada_em,
           'APROVADA' situacao, '[DADOS-EXEMPLO-RELATORIO:OS02] Manutenção preventiva mensal.' observacao,
           @gestora revisada_por_id, TIMESTAMP('2026-07-07 08:30:00') revisada_em
    UNION ALL SELECT @contrato_horizonte, @operador_joao, '2026-07-20', '2026-07-20 07:35:00', '2026-07-20 16:10:00', 'APROVADA', '[DADOS-EXEMPLO-RELATORIO:OS03] Limpeza e roçada das áreas comuns.', @gestora, '2026-07-21 10:00:00'
    UNION ALL SELECT @contrato_bosque, @operadora_marina, '2026-08-05', '2026-08-05 08:00:00', '2026-08-05 14:45:00', 'APROVADA', '[DADOS-EXEMPLO-RELATORIO:OS04] Adubação e reposição de mudas.', @gestora, '2026-08-06 09:15:00'
    UNION ALL SELECT @contrato_jardim, @operador_base, '2026-08-19', '2026-08-19 07:50:00', '2026-08-19 16:40:00', 'APROVADA', '[DADOS-EXEMPLO-RELATORIO:OS05] Poda e recolhimento de resíduos.', @gestora, '2026-08-20 11:20:00'
    UNION ALL SELECT @contrato_horizonte, @operador_joao, '2026-09-03', '2026-09-03 07:30:00', '2026-09-03 15:50:00', 'APROVADA', '[DADOS-EXEMPLO-RELATORIO:OS06] Conservação do estacionamento.', @gestora, '2026-09-04 08:45:00'
    UNION ALL SELECT @contrato_bosque, @operadora_marina, '2026-09-17', '2026-09-17 08:15:00', '2026-09-17 16:00:00', 'FINALIZADA', '[DADOS-EXEMPLO-RELATORIO:OS07] Serviço concluído e aguardando conferência.', NULL, NULL
    UNION ALL SELECT @contrato_jardim, @operador_base, '2026-09-29', '2026-09-29 07:45:00', NULL, 'DEVOLVIDA', '[DADOS-EXEMPLO-RELATORIO:OS08] Irrigação com vazamento identificado. Devolução: revisar ponto 12.', @gestora, '2026-09-30 09:10:00'
    UNION ALL SELECT @contrato_jardim, @operadora_marina, '2026-10-02', '2026-10-02 07:25:00', '2026-10-02 15:10:00', 'APROVADA', '[DADOS-EXEMPLO-RELATORIO:OS09] Manutenção dos jardins concluída.', @gestora, '2026-10-03 08:20:00'
    UNION ALL SELECT @contrato_horizonte, @operador_joao, '2026-10-06', '2026-10-06 08:05:00', '2026-10-06 16:30:00', 'FINALIZADA', '[DADOS-EXEMPLO-RELATORIO:OS10] Roçada finalizada; evidências enviadas.', NULL, NULL
    UNION ALL SELECT @contrato_bosque, @operadora_marina, '2026-10-10', '2026-10-10 07:50:00', NULL, 'ABERTA', '[DADOS-EXEMPLO-RELATORIO:OS11] Serviço programado para a praça central.', NULL, NULL
    UNION ALL SELECT @contrato_horizonte, @operador_joao, '2026-10-12', '2026-10-12 08:20:00', NULL, 'CANCELADA', '[DADOS-EXEMPLO-RELATORIO:OS12] Atendimento cancelado por chuva intensa. Cancelamento: reagendar com o responsável.', NULL, NULL
) nova
WHERE NOT EXISTS (
    SELECT 1 FROM ordens_servico existente
    WHERE existente.observacao LIKE CONCAT(SUBSTRING_INDEX(nova.observacao, ']', 1), ']%')
);

SET @atividade_poda = (SELECT id FROM atividades WHERE nome = 'Poda de árvores e arbustos' ORDER BY id LIMIT 1);
SET @atividade_rocada = (SELECT id FROM atividades WHERE nome = 'Roçada de área verde' ORDER BY id LIMIT 1);
SET @atividade_adubacao = (SELECT id FROM atividades WHERE nome = 'Adubação de canteiros' ORDER BY id LIMIT 1);
SET @atividade_irrigacao = (SELECT id FROM atividades WHERE nome = 'Manutenção de irrigação' ORDER BY id LIMIT 1);
SET @atividade_plantio = (SELECT id FROM atividades WHERE nome = 'Plantio de mudas' ORDER BY id LIMIT 1);
SET @atividade_limpeza = (SELECT id FROM atividades WHERE nome = 'Limpeza de áreas externas' ORDER BY id LIMIT 1);
SET @local_jardim_port = (SELECT id FROM locais_operacionais WHERE empreendimento_id = @emp_jardim AND codigo = 'JDA-PORT');
SET @local_jardim_lazer = (SELECT id FROM locais_operacionais WHERE empreendimento_id = @emp_jardim AND codigo = 'JDA-LAZER');
SET @local_horizonte_bloco = (SELECT id FROM locais_operacionais WHERE empreendimento_id = @emp_horizonte AND codigo = 'PEH-BLOCO-A');
SET @local_horizonte_estac = (SELECT id FROM locais_operacionais WHERE empreendimento_id = @emp_horizonte AND codigo = 'PEH-ESTAC');
SET @local_bosque_praca = (SELECT id FROM locais_operacionais WHERE empreendimento_id = @emp_bosque AND codigo = 'CBV-PRACA');
SET @local_bosque_trilha = (SELECT id FROM locais_operacionais WHERE empreendimento_id = @emp_bosque AND codigo = 'CBV-TRILHA');

-- Dois serviços em cada ordem, suficientes para demonstrar totais por atividade e local.
INSERT INTO itens_os (ordem_servico_id, atividade_id, local_id, descricao, quantidade, unidade, situacao_execucao)
SELECT os.id, dados.atividade_id, dados.local_id, dados.descricao, dados.quantidade, dados.unidade, dados.situacao
FROM ordens_servico os
JOIN (
    SELECT 'OS02' chave, @atividade_adubacao atividade_id, @local_jardim_port local_id, 'Adubação dos canteiros da entrada' descricao, 180.00 quantidade, 'm²' unidade, 'CONCLUIDO' situacao
    UNION ALL SELECT 'OS02', @atividade_irrigacao, @local_jardim_lazer, 'Revisão dos aspersores da área de lazer', 12.00, 'ponto', 'CONCLUIDO'
    UNION ALL SELECT 'OS03', @atividade_rocada, @local_horizonte_estac, 'Roçada do entorno do estacionamento', 950.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS03', @atividade_limpeza, @local_horizonte_bloco, 'Recolhimento de folhas e resíduos verdes', 720.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS04', @atividade_plantio, @local_bosque_praca, 'Reposição de espécies ornamentais', 42.00, 'muda', 'CONCLUIDO'
    UNION ALL SELECT 'OS04', @atividade_adubacao, @local_bosque_trilha, 'Adubação orgânica nas bordas da trilha', 310.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS05', @atividade_poda, @local_jardim_lazer, 'Poda de formação dos arbustos', 36.00, 'unidade', 'CONCLUIDO'
    UNION ALL SELECT 'OS05', @atividade_limpeza, @local_jardim_port, 'Limpeza após a poda', 260.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS06', @atividade_rocada, @local_horizonte_estac, 'Roçada mecanizada das ilhas verdes', 680.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS06', @atividade_poda, @local_horizonte_bloco, 'Poda de cercas vivas', 48.00, 'unidade', 'CONCLUIDO'
    UNION ALL SELECT 'OS07', @atividade_limpeza, @local_bosque_trilha, 'Limpeza geral da trilha', 1100.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS07', @atividade_poda, @local_bosque_praca, 'Poda dos arbustos da praça', 28.00, 'unidade', 'CONCLUIDO'
    UNION ALL SELECT 'OS08', @atividade_irrigacao, @local_jardim_lazer, 'Inspeção da rede de irrigação', 18.00, 'ponto', 'PARCIAL'
    UNION ALL SELECT 'OS09', @atividade_adubacao, @local_jardim_port, 'Adubação de manutenção', 210.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS09', @atividade_plantio, @local_jardim_lazer, 'Plantio de forrações', 65.00, 'muda', 'CONCLUIDO'
    UNION ALL SELECT 'OS10', @atividade_rocada, @local_horizonte_estac, 'Roçada da faixa lateral', 870.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS10', @atividade_limpeza, @local_horizonte_bloco, 'Limpeza e acabamento', 540.00, 'm²', 'CONCLUIDO'
    UNION ALL SELECT 'OS11', @atividade_poda, @local_bosque_praca, 'Poda programada para a praça', 24.00, 'unidade', 'PARCIAL'
) dados ON os.observacao LIKE CONCAT('[DADOS-EXEMPLO-RELATORIO:', dados.chave, ']%')
WHERE NOT EXISTS (
    SELECT 1 FROM itens_os item
    WHERE item.ordem_servico_id = os.id AND item.descricao = dados.descricao
);

-- Evidências para seis ordens. O conteúdo binário parte de uma foto já cadastrada.
SET @foto_modelo = (SELECT foto_id FROM foto_conteudos ORDER BY foto_id LIMIT 1);

INSERT INTO fotos
    (item_os_id, tipo, legenda, arquivo_nome_original, arquivo_nome_armazenado, conteudo_tipo,
     tamanho_bytes, capturada_em, origem_data_captura, enviada_em, situacao)
SELECT item.id, tipo.tipo, CONCAT(tipo.legenda, ' - ', chave.chave), CONCAT(LOWER(tipo.tipo), '.jpg'),
       CONCAT('exemplo-relatorio-', LOWER(chave.chave), '-', LOWER(tipo.tipo), '.jpg'), 'image/jpeg',
       (SELECT LENGTH(dados) FROM foto_conteudos WHERE foto_id = @foto_modelo),
       os.data_execucao + INTERVAL IF(tipo.tipo = 'ANTES', 8, 15) HOUR,
       'Dados de demonstração', os.data_execucao + INTERVAL IF(tipo.tipo = 'ANTES', 8, 16) HOUR,
       IF(os.situacao = 'APROVADA', 'APROVADA', 'PENDENTE')
FROM (SELECT 'OS02' chave UNION ALL SELECT 'OS03' UNION ALL SELECT 'OS04'
      UNION ALL SELECT 'OS05' UNION ALL SELECT 'OS06' UNION ALL SELECT 'OS09') chave
JOIN ordens_servico os ON os.observacao LIKE CONCAT('[DADOS-EXEMPLO-RELATORIO:', chave.chave, ']%')
-- Recupera o primeiro item de cada ordem sem subconsulta na condição ON.
JOIN (
    SELECT ordem_servico_id, MIN(id) AS primeiro_item_id
    FROM itens_os
    GROUP BY ordem_servico_id
) primeiro_item ON primeiro_item.ordem_servico_id = os.id
JOIN itens_os item ON item.id = primeiro_item.primeiro_item_id
CROSS JOIN (SELECT 'ANTES' tipo, 'Situação antes do serviço' legenda
            UNION ALL SELECT 'DEPOIS', 'Resultado após o serviço') tipo
WHERE @foto_modelo IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM fotos foto
      WHERE foto.arquivo_nome_armazenado = CONCAT('exemplo-relatorio-', LOWER(chave.chave), '-', LOWER(tipo.tipo), '.jpg')
  );

INSERT INTO foto_conteudos (foto_id, dados)
SELECT foto.id, modelo.dados
FROM fotos foto
JOIN foto_conteudos modelo ON modelo.foto_id = @foto_modelo
LEFT JOIN foto_conteudos existente ON existente.foto_id = foto.id
WHERE foto.arquivo_nome_armazenado LIKE 'exemplo-relatorio-%'
  AND existente.foto_id IS NULL;

COMMIT;
