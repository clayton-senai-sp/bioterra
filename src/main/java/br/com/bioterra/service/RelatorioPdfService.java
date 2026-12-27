package br.com.bioterra.service;

import br.com.bioterra.dto.RelatorioFiltro;
import br.com.bioterra.dto.RelatorioLinha;
import br.com.bioterra.dto.RelatorioResultado;
import br.com.bioterra.model.Foto;
import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.OrdemServico;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

@Service
public class RelatorioPdfService {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final FotoService fotoService;

    public RelatorioPdfService(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    public byte[] gerar(RelatorioFiltro filtro, RelatorioResultado resultado, String emissor,
                        String empreendimento, String contrato) {
        String html = montarDocumento(filtro, resultado, emissor, empreendimento, contrato);
        try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(saida);
            builder.run();
            return saida.toByteArray();
        } catch (Exception erro) {
            throw new IllegalStateException("Não foi possível gerar o arquivo PDF do relatório.", erro);
        }
    }

    private String montarDocumento(RelatorioFiltro filtro, RelatorioResultado resultado, String emissor,
                                    String empreendimento, String contrato) {
        StringBuilder html = new StringBuilder(32_768);
        html.append("<!DOCTYPE html><html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"pt-BR\"><head>")
                .append("<meta charset=\"UTF-8\"/><title>Relatório de serviços prestados</title><style>")
                .append(estilos()).append("</style></head><body>")
                .append("<div class=\"header\"><table><tr><td class=\"brand\">")
                .append(logo()).append("</td><td><span class=\"eyebrow\">RELATÓRIO OPERACIONAL</span>")
                .append("<h1>Serviços prestados</h1><p class=\"periodo\">")
                .append(esc(filtro.getInicio().format(DATA))).append(" a ").append(esc(filtro.getFim().format(DATA)))
                .append("</p></td><td class=\"emissao\"><span>Emitido em</span><strong>")
                .append(esc(resultado.geradoEm().format(DATA_HORA))).append("</strong><span>Responsável</span><strong>")
                .append(esc(emissor)).append("</strong></td></tr></table></div>")
                .append("<div class=\"identificacao\"><table><tr>")
                .append(campo("Empreendimento", empreendimento))
                .append(campo("Contrato", contrato))
                .append(campo("Situação", filtro.getSituacao() == null ? "Todas as situações" : filtro.getSituacao().getDescricao()))
                .append("</tr></table></div>")
                .append("<div class=\"metricas\"><table><tr>")
                .append(metrica(resultado.totalOrdens(), "ordens de serviço"))
                .append(metrica(resultado.totalServicos(), "serviços registrados"))
                .append(metrica(resultado.locaisAtendidos(), "locais atendidos"))
                .append(metrica(resultado.fotosAprovadas() + " / " + resultado.totalFotos(), "fotos aprovadas"))
                .append("</tr></table></div>")
                .append("<div class=\"section-title\"><span>01</span><div><h2>Serviços executados</h2>")
                .append("<p>Detalhamento dos registros e suas evidências fotográficas.</p></div></div>");

        if (resultado.isVazio()) {
            html.append("<div class=\"empty\">Nenhum registro encontrado para os filtros informados.</div>");
        } else {
            for (RelatorioLinha linha : resultado.linhas()) adicionarServico(html, linha);
        }

        html.append("<div class=\"footer-note\"><div class=\"assinatura\"><span>Responsável pela emissão</span><strong>")
                .append(esc(emissor)).append("</strong></div>")
                .append("<p>Documento gerado pelo sistema Bioterra a partir dos registros operacionais e evidências cadastradas.</p></div>")
                .append("</body></html>");
        return html.toString();
    }

    private void adicionarServico(StringBuilder html, RelatorioLinha linha) {
        OrdemServico ordem = linha.ordem();
        ItemOS item = linha.item();
        html.append("<div class=\"service\"><table class=\"service-head\"><tr>")
                .append("<td><span>ORDEM DE SERVIÇO</span><strong>OS #").append(ordem.getId()).append("</strong><small>")
                .append(esc(ordem.getDataExecucao().format(DATA))).append("</small></td>")
                .append("<td class=\"wide\"><span>EMPREENDIMENTO E CONTRATO</span><strong>")
                .append(esc(ordem.getContrato().getEmpreendimento().getNome())).append("</strong><small>")
                .append(esc(ordem.getContrato().getNumero())).append("</small></td>")
                .append("<td><span>OPERADOR</span><strong>").append(esc(ordem.getOperador().getNome()))
                .append("</strong><small>").append(esc(ordem.getSituacao().getDescricao())).append("</small></td>")
                .append("</tr></table>");

        if (item == null) {
            html.append("<div class=\"no-service\">Esta ordem não possui serviço registrado.</div></div>");
            return;
        }

        html.append("<table class=\"service-data\"><tr>")
                .append(dado("Atividade", item.getAtividade().getNome()))
                .append(dado("Local", item.getLocal().getNome()))
                .append(dado("Quantidade", quantidade(item)))
                .append(dado("Execução", item.getSituacaoExecucao().getDescricao()))
                .append("</tr></table>");
        if (item.getDescricao() != null && !item.getDescricao().isBlank()) {
            html.append("<div class=\"description\"><span>DESCRIÇÃO DO SERVIÇO</span><p>")
                    .append(esc(item.getDescricao())).append("</p></div>");
        }
        html.append("<table class=\"evidence-title\"><tr><td><strong>Evidências do serviço</strong></td><td class=\"evidence-count\">")
                .append(linha.totalFotos() == 0 ? "Nenhuma foto registrada" : linha.totalFotos() + " foto(s) vinculada(s)")
                .append("</td></tr></table>");
        adicionarFotos(html, linha.fotos());
        html.append("</div>");
    }

    private void adicionarFotos(StringBuilder html, List<Foto> fotos) {
        if (fotos.isEmpty()) {
            html.append("<div class=\"no-evidence\">Este serviço ainda não possui fotografias de evidência.</div>");
            return;
        }
        html.append("<table class=\"photos\">");
        for (int i = 0; i < fotos.size(); i += 2) {
            html.append("<tr>");
            adicionarFoto(html, fotos.get(i));
            if (i + 1 < fotos.size()) adicionarFoto(html, fotos.get(i + 1));
            else html.append("<td class=\"photo empty-photo\"></td>");
            html.append("</tr>");
        }
        html.append("</table>");
    }

    private void adicionarFoto(StringBuilder html, Foto foto) {
        html.append("<td class=\"photo\"><div class=\"photo-box\">");
        String imagem = imagem(foto);
        if (imagem == null) html.append("<div class=\"image-unavailable\">Imagem indisponível</div>");
        else html.append("<img src=\"").append(imagem).append("\" alt=\"Evidência do serviço\"/>");
        html.append("<div class=\"caption\"><strong>").append(esc(foto.getTipo().getDescricao())).append("</strong><span>")
                .append(esc(foto.getLegenda() == null || foto.getLegenda().isBlank()
                        ? foto.getSituacao().getDescricao() : foto.getLegenda()))
                .append("</span></div></div></td>");
    }

    private String imagem(Foto foto) {
        try {
            Resource recurso = fotoService.carregarArquivo(foto);
            byte[] conteudo;
            try (var entrada = recurso.getInputStream()) { conteudo = entrada.readAllBytes(); }
            BufferedImage original = ImageIO.read(new ByteArrayInputStream(conteudo));
            if (original == null) return null;
            BufferedImage orientada = aplicarOrientacao(original, orientacao(conteudo, foto.getConteudoTipo()));
            BufferedImage preparada = recortarParaRelatorio(orientada);
            try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
                ImageIO.write(preparada, "jpg", saida);
                return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(saida.toByteArray());
            }
        } catch (Exception erro) {
            return null;
        }
    }

    private int orientacao(byte[] conteudo, String tipo) {
        if (tipo == null || !tipo.toLowerCase().contains("jpeg")) return 1;
        if (conteudo.length < 4 || unsigned(conteudo[0]) != 0xff || unsigned(conteudo[1]) != 0xd8) return 1;
        int posicao = 2;
        while (posicao + 4 <= conteudo.length) {
            if (unsigned(conteudo[posicao]) != 0xff) return 1;
            int marcador = unsigned(conteudo[posicao + 1]);
            posicao += 2;
            if (marcador == 0xd9 || marcador == 0xda) return 1;
            int tamanhoSegmento = inteiro16(conteudo, posicao, false);
            if (tamanhoSegmento < 2 || posicao + tamanhoSegmento > conteudo.length) return 1;
            int inicioSegmento = posicao + 2;
            if (marcador == 0xe1 && tamanhoSegmento >= 14 && exif(conteudo, inicioSegmento)) {
                return orientacaoExif(conteudo, inicioSegmento + 6, posicao + tamanhoSegmento);
            }
            posicao += tamanhoSegmento;
        }
        return 1;
    }

    private int orientacaoExif(byte[] conteudo, int inicioTiff, int limite) {
        if (inicioTiff + 8 > limite) return 1;
        boolean littleEndian;
        int primeiro = unsigned(conteudo[inicioTiff]);
        int segundo = unsigned(conteudo[inicioTiff + 1]);
        if (primeiro == 'I' && segundo == 'I') littleEndian = true;
        else if (primeiro == 'M' && segundo == 'M') littleEndian = false;
        else return 1;
        if (inteiro16(conteudo, inicioTiff + 2, littleEndian) != 42) return 1;
        long deslocamentoIfd = inteiro32(conteudo, inicioTiff + 4, littleEndian);
        if (deslocamentoIfd < 0 || deslocamentoIfd > Integer.MAX_VALUE) return 1;
        int inicioIfd = inicioTiff + (int) deslocamentoIfd;
        if (inicioIfd + 2 > limite) return 1;
        int quantidade = inteiro16(conteudo, inicioIfd, littleEndian);
        for (int indice = 0; indice < quantidade; indice++) {
            int entrada = inicioIfd + 2 + indice * 12;
            if (entrada + 12 > limite) return 1;
            if (inteiro16(conteudo, entrada, littleEndian) == 0x0112) {
                int valor = inteiro16(conteudo, entrada + 8, littleEndian);
                return valor >= 1 && valor <= 8 ? valor : 1;
            }
        }
        return 1;
    }

    private boolean exif(byte[] conteudo, int posicao) {
        return posicao + 6 <= conteudo.length
                && conteudo[posicao] == 'E' && conteudo[posicao + 1] == 'x'
                && conteudo[posicao + 2] == 'i' && conteudo[posicao + 3] == 'f'
                && conteudo[posicao + 4] == 0 && conteudo[posicao + 5] == 0;
    }

    private int inteiro16(byte[] conteudo, int posicao, boolean littleEndian) {
        if (posicao < 0 || posicao + 2 > conteudo.length) return -1;
        int primeiro = unsigned(conteudo[posicao]);
        int segundo = unsigned(conteudo[posicao + 1]);
        return littleEndian ? primeiro | segundo << 8 : primeiro << 8 | segundo;
    }

    private long inteiro32(byte[] conteudo, int posicao, boolean littleEndian) {
        if (posicao < 0 || posicao + 4 > conteudo.length) return -1;
        long a = unsigned(conteudo[posicao]);
        long b = unsigned(conteudo[posicao + 1]);
        long c = unsigned(conteudo[posicao + 2]);
        long d = unsigned(conteudo[posicao + 3]);
        return littleEndian ? a | b << 8 | c << 16 | d << 24 : a << 24 | b << 16 | c << 8 | d;
    }

    private int unsigned(byte valor) {
        return valor & 0xff;
    }

    private BufferedImage aplicarOrientacao(BufferedImage origem, int orientacao) {
        if (orientacao != 3 && orientacao != 6 && orientacao != 8) return origem;
        int largura = origem.getWidth();
        int altura = origem.getHeight();
        boolean trocaDimensoes = orientacao == 6 || orientacao == 8;
        BufferedImage destino = new BufferedImage(trocaDimensoes ? altura : largura,
                trocaDimensoes ? largura : altura, BufferedImage.TYPE_INT_RGB);
        Graphics2D grafico = destino.createGraphics();
        AffineTransform transformacao = new AffineTransform();
        if (orientacao == 3) {
            transformacao.translate(largura, altura);
            transformacao.rotate(Math.PI);
        } else if (orientacao == 6) {
            transformacao.translate(altura, 0);
            transformacao.rotate(Math.PI / 2);
        } else {
            transformacao.translate(0, largura);
            transformacao.rotate(-Math.PI / 2);
        }
        grafico.drawImage(origem, transformacao, null);
        grafico.dispose();
        return destino;
    }

    private BufferedImage recortarParaRelatorio(BufferedImage origem) {
        int destinoLargura = 800;
        int destinoAltura = 450;
        double proporcaoDestino = destinoLargura / (double) destinoAltura;
        int corteLargura = origem.getWidth();
        int corteAltura = origem.getHeight();
        if (corteLargura / (double) corteAltura > proporcaoDestino) {
            corteLargura = (int) Math.round(corteAltura * proporcaoDestino);
        } else {
            corteAltura = (int) Math.round(corteLargura / proporcaoDestino);
        }
        int x = Math.max(0, (origem.getWidth() - corteLargura) / 2);
        int y = Math.max(0, (origem.getHeight() - corteAltura) / 2);
        BufferedImage destino = new BufferedImage(destinoLargura, destinoAltura, BufferedImage.TYPE_INT_RGB);
        Graphics2D grafico = destino.createGraphics();
        grafico.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        grafico.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        grafico.drawImage(origem, 0, 0, destinoLargura, destinoAltura,
                x, y, x + corteLargura, y + corteAltura, null);
        grafico.dispose();
        return destino;
    }

    private String logo() {
        try {
            byte[] conteudo = new ClassPathResource("static/assets/logoso.png").getInputStream().readAllBytes();
            return "<img src=\"data:image/png;base64," + Base64.getEncoder().encodeToString(conteudo) + "\" alt=\"Bioterra\"/>";
        } catch (IOException erro) {
            return "<strong class=\"brand-text\">BIOTERRA</strong>";
        }
    }

    private String campo(String rotulo, String valor) {
        return "<td><span>" + esc(rotulo) + "</span><strong>" + esc(valor) + "</strong></td>";
    }
    private String metrica(Object valor, String rotulo) {
        return "<td><strong>" + esc(String.valueOf(valor)) + "</strong><span>" + esc(rotulo) + "</span></td>";
    }
    private String dado(String rotulo, String valor) {
        return "<td><span>" + esc(rotulo) + "</span><strong>" + esc(valor) + "</strong></td>";
    }
    private String quantidade(ItemOS item) {
        BigDecimal quantidade = item.getQuantidade();
        if (quantidade == null) return "Não informada";
        String unidade = item.getUnidade() == null ? "" : " " + item.getUnidade();
        return quantidade.stripTrailingZeros().toPlainString() + unidade;
    }
    private String esc(String valor) {
        if (valor == null) return "";
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private String estilos() {
        return """
                @page { size: A4; margin: 13mm 12mm 16mm; @bottom-center { content: \"Bioterra - Página \" counter(page) \" de \" counter(pages); color: #6b776f; font-size: 8px; } }
                * { box-sizing: border-box; }
                body { margin: 0; color: #173228; font-family: Arial, Helvetica, sans-serif; font-size: 9px; line-height: 1.35; }
                table { width: 100%; border-collapse: collapse; }
                .header { background: #123f31; color: white; border-bottom: 4px solid #9c3e49; padding: 15px 16px; border-radius: 10px 10px 0 0; }
                .header td { vertical-align: middle; }
                .brand { width: 70px; padding-right: 12px; }
                .brand img { width: 54px; height: 54px; background: white; border-radius: 50%; padding: 4px; }
                .brand-text { font-size: 12px; color: #dcebdc; }
                .eyebrow { display: block; color: #d8e9a8; font-size: 8px; font-weight: bold; letter-spacing: 1.2px; }
                h1 { font-size: 25px; margin: 3px 0 1px; line-height: 1.05; }
                .periodo { margin: 0; color: #e9f2ed; font-size: 11px; }
                .emissao { width: 145px; border-left: 1px solid #55766b; padding-left: 14px; }
                .emissao span, .emissao strong { display: block; }
                .emissao span { color: #bdd0c8; font-size: 7px; text-transform: uppercase; margin-top: 3px; }
                .emissao strong { font-size: 9px; margin-bottom: 5px; }
                .identificacao { border: 1px solid #d9e4dc; border-top: 0; background: #f5f8f4; padding: 9px 12px; }
                .identificacao td { width: 33.33%; border-right: 1px solid #d9e4dc; padding: 1px 10px; }
                .identificacao td:last-child { border-right: 0; }
                .identificacao span, .service span, .service-data span, .description span { display: block; color: #708077; font-size: 7px; text-transform: uppercase; letter-spacing: .4px; }
                .identificacao strong { display: block; font-size: 10px; margin-top: 2px; }
                .metricas { margin: 10px 0 15px; }
                .metricas td { width: 25%; text-align: center; background: #edf5ed; border: 1px solid #d2e4d4; padding: 9px 4px; }
                .metricas strong { display: block; color: #287a4d; font-size: 18px; line-height: 1; }
                .metricas span { color: #52645a; font-size: 8px; }
                .section-title { margin: 0 0 9px; border-bottom: 2px solid #2b8052; padding-bottom: 6px; }
                .section-title > span { display: inline-block; background: #2b8052; color: white; width: 25px; height: 25px; border-radius: 13px; text-align: center; padding-top: 6px; font-weight: bold; vertical-align: top; }
                .section-title > div { display: inline-block; margin-left: 8px; vertical-align: top; }
                h2 { margin: 0; font-size: 15px; }
                .section-title p { margin: 0; color: #6b776f; }
                .service { border: 1px solid #cfdcd3; border-radius: 7px; margin: 0 0 10px; page-break-inside: auto; }
                .service-head { background: #f0f6f1; }
                .service-head td { width: 24%; padding: 8px 9px; vertical-align: top; border-right: 1px solid #d9e4dc; }
                .service-head td.wide { width: 52%; }
                .service-head td:last-child { border-right: 0; }
                .service strong { display: block; font-size: 9.5px; margin-top: 2px; }
                .service small { display: block; color: #65756c; font-size: 8px; }
                .service-data td { width: 25%; padding: 7px 9px; border-top: 1px solid #dce5df; border-right: 1px solid #e0e8e2; }
                .service-data td:last-child { border-right: 0; }
                .description { padding: 7px 9px; border-top: 1px solid #e0e8e2; }
                .description p { margin: 2px 0 0; color: #405148; }
                .evidence-title { background: #f8faf8; border-top: 1px solid #dce5df; table-layout: fixed; }
                .evidence-title td { width: 50%; padding: 7px 9px; }
                .evidence-title strong { display: inline; color: #245d3e; }
                .evidence-title .evidence-count { text-align: right; color: #708077; font-size: 8px; }
                .photos { border-top: 1px solid #e1e8e3; table-layout: fixed; }
                .photos tr { page-break-inside: avoid; }
                .photo { width: 50%; padding: 7px; vertical-align: top; }
                .photo-box { border: 1px solid #d6e1d9; border-radius: 5px; overflow: hidden; background: #f6f8f6; }
                .photo img { display: block; width: 100%; height: auto; }
                .caption { padding: 5px 7px; background: white; }
                .caption strong { display: inline; color: #2b8052; font-size: 8px; }
                .caption span { display: block; text-transform: none; font-size: 8px; color: #56675e; margin-top: 1px; }
                .empty-photo { border: 0; }
                .image-unavailable { height: 155px; padding-top: 70px; text-align: center; color: #7b8880; }
                .no-evidence, .no-service { color: #738078; font-style: italic; padding: 10px; border-top: 1px solid #e1e8e3; }
                .empty { padding: 28px; text-align: center; border: 1px dashed #b7c7bc; color: #6c786f; }
                .footer-note { margin-top: 24px; border-top: 1px solid #cbd7cf; padding-top: 12px; page-break-inside: avoid; }
                .assinatura { width: 230px; border-top: 1px solid #56675e; padding-top: 5px; margin-top: 24px; }
                .assinatura span, .assinatura strong { display: block; }
                .assinatura span { color: #78847d; font-size: 8px; }
                .footer-note p { color: #77827b; font-size: 7px; margin-top: 12px; }
                """;
    }
}
