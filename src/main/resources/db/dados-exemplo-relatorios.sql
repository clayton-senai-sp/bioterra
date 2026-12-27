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
