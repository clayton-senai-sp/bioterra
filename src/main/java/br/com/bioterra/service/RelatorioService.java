package br.com.bioterra.service;

import br.com.bioterra.dto.RelatorioFiltro;
import br.com.bioterra.dto.RelatorioLinha;
import br.com.bioterra.dto.RelatorioResultado;
import br.com.bioterra.model.Foto;
import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.OrdemServico;
import br.com.bioterra.model.SituacaoFoto;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RelatorioService {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final OrdemServicoService ordemService;
    private final ItemOSService itemService;
    private final FotoService fotoService;

    public RelatorioService(OrdemServicoService ordemService, ItemOSService itemService, FotoService fotoService) {
        this.ordemService = ordemService;
        this.itemService = itemService;
        this.fotoService = fotoService;
    }

    public RelatorioResultado gerar(RelatorioFiltro filtro) {
        validarPeriodo(filtro);

        List<OrdemServico> ordens = ordemService.listar().stream()
                .filter(ordem -> !ordem.getDataExecucao().isBefore(filtro.getInicio()))
                .filter(ordem -> !ordem.getDataExecucao().isAfter(filtro.getFim()))
                .filter(ordem -> filtro.getEmpreendimentoId() == null
                        || ordem.getContrato().getEmpreendimento().getId().equals(filtro.getEmpreendimentoId()))
                .filter(ordem -> filtro.getContratoId() == null
                        || ordem.getContrato().getId().equals(filtro.getContratoId()))
                .filter(ordem -> filtro.getOperadorId() == null
                        || ordem.getOperador().getId().equals(filtro.getOperadorId()))
                .filter(ordem -> filtro.getSituacao() == null || ordem.getSituacao() == filtro.getSituacao())
                .sorted(Comparator.comparing(OrdemServico::getDataExecucao).reversed()
                        .thenComparing(Comparator.comparing(OrdemServico::getId).reversed()))
                .toList();

        Set<Long> idsOrdens = ordens.stream().map(OrdemServico::getId).collect(Collectors.toSet());
        Map<Long, List<ItemOS>> itensPorOrdem = itemService.listar().stream()
                .filter(item -> idsOrdens.contains(item.getOrdemServico().getId()))
                .filter(item -> filtro.getAtividadeId() == null || item.getAtividade().getId().equals(filtro.getAtividadeId()))
                .filter(item -> filtro.getLocalId() == null || item.getLocal().getId().equals(filtro.getLocalId()))
                .collect(Collectors.groupingBy(item -> item.getOrdemServico().getId()));

        List<Foto> todasFotos = fotoService.listar();
        Map<Long, List<Foto>> fotosPorItem = todasFotos.stream()
                .collect(Collectors.groupingBy(foto -> foto.getItem().getId()));

        boolean filtraServico = filtro.getAtividadeId() != null || filtro.getLocalId() != null;
        List<RelatorioLinha> linhas = new ArrayList<>();
        for (OrdemServico ordem : ordens) {
            List<ItemOS> itens = itensPorOrdem.getOrDefault(ordem.getId(), List.of());
            if (filtraServico && itens.isEmpty()) continue;
            if (itens.isEmpty()) {
                linhas.add(new RelatorioLinha(ordem, null, 0, 0, List.of()));
                continue;
            }
            itens.stream().sorted(Comparator.comparing(ItemOS::getId)).forEach(item -> {
                List<Foto> fotos = fotosPorItem.getOrDefault(item.getId(), List.of());
                linhas.add(new RelatorioLinha(item.getOrdemServico(), item, fotos.size(),
                        fotos.stream().filter(foto -> foto.getSituacao() == SituacaoFoto.APROVADA).count(),
                        fotos.stream().sorted(Comparator.comparing(Foto::getTipo)
                                .thenComparing(Foto::getId)).toList()));
            });
        }

        Set<Long> idsItens = linhas.stream().filter(RelatorioLinha::isTemServico)
                .map(linha -> linha.item().getId()).collect(Collectors.toSet());
        List<Foto> fotos = todasFotos.stream()
                .filter(foto -> idsItens.contains(foto.getItem().getId()))
                .sorted(Comparator.comparing(Foto::getId).reversed())
                .toList();
        long aprovadas = fotos.stream().filter(foto -> foto.getSituacao() == SituacaoFoto.APROVADA).count();
        long totalOrdens = linhas.stream().map(linha -> linha.ordem().getId()).distinct().count();
        long totalServicos = linhas.stream().filter(RelatorioLinha::isTemServico).count();
        long locais = linhas.stream().filter(RelatorioLinha::isTemServico)
                .map(linha -> linha.item().getLocal().getId()).distinct().count();
        long atividades = linhas.stream().filter(RelatorioLinha::isTemServico)
                .map(linha -> linha.item().getAtividade().getId()).distinct().count();
        int percentual = fotos.isEmpty() ? 0 : (int) Math.round(aprovadas * 100.0 / fotos.size());

        return new RelatorioResultado(List.copyOf(linhas), fotos, totalOrdens, totalServicos, fotos.size(),
                aprovadas, locais, atividades, percentual, LocalDateTime.now());
    }

    public byte[] gerarCsv(RelatorioFiltro filtro) {
        RelatorioResultado resultado = gerar(filtro);
        StringBuilder csv = new StringBuilder("OS;Data;Empreendimento;Contrato;Operador;Situação da OS;Atividade;Local;Descrição;Quantidade;Unidade;Execução;Fotos;Fotos aprovadas\r\n");
        for (RelatorioLinha linha : resultado.linhas()) {
            OrdemServico ordem = linha.ordem();
            ItemOS item = linha.item();
            adicionar(csv, "OS " + ordem.getId());
            adicionar(csv, ordem.getDataExecucao().format(DATA));
            adicionar(csv, ordem.getContrato().getEmpreendimento().getNome());
            adicionar(csv, ordem.getContrato().getNumero());
            adicionar(csv, ordem.getOperador().getNome());
            adicionar(csv, ordem.getSituacao().getDescricao());
            adicionar(csv, item == null ? "" : item.getAtividade().getNome());
            adicionar(csv, item == null ? "" : item.getLocal().getNome());
            adicionar(csv, item == null ? "Sem serviço registrado" : item.getDescricao());
            adicionar(csv, item == null || item.getQuantidade() == null ? "" : item.getQuantidade().toPlainString());
            adicionar(csv, item == null || item.getUnidade() == null ? "" : item.getUnidade());
            adicionar(csv, item == null ? "" : item.getSituacaoExecucao().getDescricao());
            adicionar(csv, Long.toString(linha.totalFotos()));
            ultima(csv, Long.toString(linha.fotosAprovadas()));
        }
        byte[] conteudo = csv.toString().getBytes(StandardCharsets.UTF_8);
        byte[] comBom = new byte[conteudo.length + 3];
        comBom[0] = (byte) 0xEF; comBom[1] = (byte) 0xBB; comBom[2] = (byte) 0xBF;
        System.arraycopy(conteudo, 0, comBom, 3, conteudo.length);
        return comBom;
    }

    private void validarPeriodo(RelatorioFiltro filtro) {
        if (filtro.getInicio() == null || filtro.getFim() == null) {
            throw new IllegalArgumentException("Informe as datas inicial e final do relatório.");
        }
        if (filtro.getInicio().isAfter(filtro.getFim())) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }
    }

    private void adicionar(StringBuilder csv, String valor) { csv.append(escapar(valor)).append(';'); }
    private void ultima(StringBuilder csv, String valor) { csv.append(escapar(valor)).append("\r\n"); }
    private String escapar(String valor) {
        String seguro = valor == null ? "" : valor.replace("\"", "\"\"");
        return '"' + seguro + '"';
    }
}
