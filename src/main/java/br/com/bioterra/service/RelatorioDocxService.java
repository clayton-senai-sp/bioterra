package br.com.bioterra.service;

import br.com.bioterra.dto.RelatorioFiltro;
import br.com.bioterra.dto.RelatorioLinha;
import br.com.bioterra.dto.RelatorioResultado;
import br.com.bioterra.model.Foto;
import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.OrdemServico;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.Document;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TableRowAlign;
import org.apache.poi.wp.usermodel.HeaderFooterType;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFFooter;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSimpleField;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageOrientation;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class RelatorioDocxService {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String VERDE_ESCURO = "123F31";
    private static final String VERDE = "287A4D";
    private static final String VERDE_CLARO = "EDF5ED";
    private static final String CINZA_CLARO = "F5F8F4";
    private static final String BORDA = "D9D9D9";
    private static final String TEXTO = "173228";
    private final FotoService fotoService;

    public RelatorioDocxService(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    public byte[] gerar(RelatorioFiltro filtro, RelatorioResultado resultado, String emissor,
                        String empreendimento, String contrato) {
        try (XWPFDocument documento = new XWPFDocument();
             ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            configurarPagina(documento);
            adicionarCabecalho(documento, filtro, resultado, emissor);
            adicionarFiltros(documento, filtro, empreendimento, contrato);
            adicionarMetricas(documento, resultado);
            tituloSecao(documento, "Serviços executados",
                    "Detalhamento dos registros e suas evidências fotográficas.");

            if (resultado.isVazio()) {
                texto(documento.createParagraph(),
                        "Nenhum registro encontrado para os filtros informados.", 10, false, "6B776F");
            } else {
                for (RelatorioLinha linha : resultado.linhas()) adicionarServico(documento, linha);
            }

            XWPFParagraph assinatura = documento.createParagraph();
            assinatura.setSpacingBefore(260);
            texto(assinatura, "Responsável pela emissão: ", 9, false, "6B776F");
            texto(assinatura, emissor, 9, true, TEXTO);
            XWPFParagraph nota = documento.createParagraph();
            texto(nota, "Documento gerado pelo sistema Bioterra a partir dos registros operacionais e evidências cadastradas.",
                    8, false, "77827B");
            adicionarRodape(documento);
            documento.write(saida);
            return saida.toByteArray();
        } catch (Exception erro) {
            throw new IllegalStateException("Não foi possível gerar o arquivo Word do relatório.", erro);
        }
    }

    private void configurarPagina(XWPFDocument documento) {
        CTSectPr secao = documento.getDocument().getBody().isSetSectPr()
                ? documento.getDocument().getBody().getSectPr()
                : documento.getDocument().getBody().addNewSectPr();
        CTPageSz tamanho = secao.isSetPgSz() ? secao.getPgSz() : secao.addNewPgSz();
        tamanho.setW(BigInteger.valueOf(11906));
        tamanho.setH(BigInteger.valueOf(16838));
        tamanho.setOrient(STPageOrientation.PORTRAIT);
        CTPageMar margens = secao.isSetPgMar() ? secao.getPgMar() : secao.addNewPgMar();
        margens.setTop(BigInteger.valueOf(680));
        margens.setRight(BigInteger.valueOf(680));
        margens.setBottom(BigInteger.valueOf(850));
        margens.setLeft(BigInteger.valueOf(680));
        margens.setHeader(BigInteger.valueOf(360));
        margens.setFooter(BigInteger.valueOf(360));
    }

    private void adicionarCabecalho(XWPFDocument documento, RelatorioFiltro filtro,
                                     RelatorioResultado resultado, String emissor) throws Exception {
        XWPFTable tabela = tabela(documento, 1, 3, VERDE_ESCURO);
        tabela.getRow(0).getCell(0).setWidth("1200");
        tabela.getRow(0).getCell(1).setWidth("5700");
        tabela.getRow(0).getCell(2).setWidth("2600");
        XWPFTableCell logo = tabela.getRow(0).getCell(0);
        byte[] logoBytes = new ClassPathResource("static/assets/logoso.png").getInputStream().readAllBytes();
        XWPFRun imagem = paragrafoCelula(logo, ParagraphAlignment.CENTER).createRun();
        imagem.addPicture(new ByteArrayInputStream(logoBytes), Document.PICTURE_TYPE_PNG,
                "bioterra.png", Units.toEMU(0.52 * 72), Units.toEMU(0.52 * 72));

        XWPFParagraph titulo = paragrafoCelula(tabela.getRow(0).getCell(1), ParagraphAlignment.LEFT);
        texto(titulo, "RELATÓRIO OPERACIONAL", 8, true, "D8E9A8");
        titulo.createRun().addBreak();
        texto(titulo, "Serviços prestados", 22, true, "FFFFFF");
        titulo.createRun().addBreak();
        texto(titulo, filtro.getInicio().format(DATA) + " a " + filtro.getFim().format(DATA), 10, false, "E9F2ED");

        XWPFParagraph emissao = paragrafoCelula(tabela.getRow(0).getCell(2), ParagraphAlignment.LEFT);
        texto(emissao, "Emitido em", 7, false, "BDD0C8");
        emissao.createRun().addBreak();
        texto(emissao, resultado.geradoEm().format(DATA_HORA), 9, true, "FFFFFF");
        emissao.createRun().addBreak();
        texto(emissao, "Responsável", 7, false, "BDD0C8");
        emissao.createRun().addBreak();
        texto(emissao, emissor, 9, true, "FFFFFF");
        espacador(documento, 70);
    }

    private void adicionarFiltros(XWPFDocument documento, RelatorioFiltro filtro,
                                  String empreendimento, String contrato) {
        XWPFTable tabela = tabela(documento, 1, 3, CINZA_CLARO);
        campo(tabela.getRow(0).getCell(0), "Empreendimento", empreendimento, false);
        campo(tabela.getRow(0).getCell(1), "Contrato", contrato, false);
        campo(tabela.getRow(0).getCell(2), "Situação",
                filtro.getSituacao() == null ? "Todas as situações" : filtro.getSituacao().getDescricao(), false);
        espacador(documento, 100);
    }

    private void adicionarMetricas(XWPFDocument documento, RelatorioResultado resultado) {
        XWPFTable tabela = tabela(documento, 1, 4, VERDE_CLARO);
        metrica(tabela.getRow(0).getCell(0), resultado.totalOrdens(), "ordens de serviço");
        metrica(tabela.getRow(0).getCell(1), resultado.totalServicos(), "serviços registrados");
        metrica(tabela.getRow(0).getCell(2), resultado.locaisAtendidos(), "locais atendidos");
        metrica(tabela.getRow(0).getCell(3), resultado.fotosAprovadas() + " / " + resultado.totalFotos(), "fotos aprovadas");
        espacador(documento, 160);
    }

    private void tituloSecao(XWPFDocument documento, String titulo, String subtitulo) {
        XWPFParagraph p = documento.createParagraph();
        manterComProximo(p);
        texto(p, titulo, 15, true, TEXTO);
        XWPFParagraph sub = documento.createParagraph();
        manterComProximo(sub);
        sub.setSpacingAfter(120);
        texto(sub, subtitulo, 9, false, "6B776F");
    }

    private void adicionarServico(XWPFDocument documento, RelatorioLinha linha) {
        OrdemServico ordem = linha.ordem();
        ItemOS item = linha.item();
        XWPFTable cabecalho = tabela(documento, 1, 3, "F0F6F1");
        cabecalho.getRow(0).setCantSplitRow(true);
        campo(cabecalho.getRow(0).getCell(0), "Ordem de serviço",
                "OS #" + ordem.getId() + "\n" + ordem.getDataExecucao().format(DATA), false);
        campo(cabecalho.getRow(0).getCell(1), "Empreendimento e contrato",
                ordem.getContrato().getEmpreendimento().getNome() + "\n" + ordem.getContrato().getNumero(), false);
        campo(cabecalho.getRow(0).getCell(2), "Operador",
                ordem.getOperador().getNome() + "\n" + ordem.getSituacao().getDescricao(), false);

        if (item == null) {
            XWPFParagraph aviso = documento.createParagraph();
            aviso.setSpacingAfter(140);
            texto(aviso, "Esta ordem não possui serviço registrado.", 9, false, "738078");
            return;
        }

        XWPFTable dados = tabela(documento, 1, 4, "FFFFFF");
        campo(dados.getRow(0).getCell(0), "Atividade", item.getAtividade().getNome(), false);
        campo(dados.getRow(0).getCell(1), "Local", item.getLocal().getNome(), false);
        campo(dados.getRow(0).getCell(2), "Quantidade", quantidade(item), false);
        campo(dados.getRow(0).getCell(3), "Execução", item.getSituacaoExecucao().getDescricao(), false);

        if (item.getDescricao() != null && !item.getDescricao().isBlank()) {
            XWPFTable descricao = tabela(documento, 1, 1, "FFFFFF");
            campo(descricao.getRow(0).getCell(0), "Descrição do serviço", item.getDescricao(), false);
        }

        XWPFParagraph evidencias = documento.createParagraph();
        manterComProximo(evidencias);
        evidencias.setSpacingBefore(90);
        evidencias.setSpacingAfter(55);
        texto(evidencias, "Evidências do serviço", 10, true, VERDE);
        texto(evidencias, linha.totalFotos() == 0 ? "  Nenhuma foto registrada"
                : "  " + linha.totalFotos() + " foto(s) vinculada(s)", 8, false, "708077");
        adicionarFotos(documento, linha.fotos());
        espacador(documento, 150);
    }

    private void adicionarFotos(XWPFDocument documento, List<Foto> fotos) {
        if (fotos.isEmpty()) {
            XWPFParagraph aviso = documento.createParagraph();
            texto(aviso, "Este serviço ainda não possui fotografias de evidência.", 9, false, "738078");
            return;
        }
        XWPFTable tabela = tabela(documento, (fotos.size() + 1) / 2, 2, "FFFFFF");
        tabela.setCellMargins(70, 70, 70, 70);
        for (int i = 0; i < fotos.size(); i++) {
            XWPFTableRow linha = tabela.getRow(i / 2);
            linha.setCantSplitRow(true);
            XWPFTableCell celula = linha.getCell(i % 2);
            Foto foto = fotos.get(i);
            XWPFParagraph imagem = paragrafoCelula(celula, ParagraphAlignment.CENTER);
            byte[] conteudo = imagem(foto);
            if (conteudo == null) {
                texto(imagem, "Imagem indisponível", 9, false, "7B8880");
            } else {
                try {
                    imagem.createRun().addPicture(new ByteArrayInputStream(conteudo), Document.PICTURE_TYPE_JPEG,
                            "evidencia-" + foto.getId() + ".jpg",
                            Units.toEMU(3.18 * 72), Units.toEMU(1.79 * 72));
                } catch (Exception erro) {
                    texto(imagem, "Imagem indisponível", 9, false, "7B8880");
                }
            }
            XWPFParagraph legenda = celula.addParagraph();
            legenda.setSpacingBefore(30);
            legenda.setSpacingAfter(35);
            texto(legenda, foto.getTipo().getDescricao(), 8, true, VERDE);
            legenda.createRun().addBreak();
            texto(legenda, foto.getLegenda() == null || foto.getLegenda().isBlank()
                    ? foto.getSituacao().getDescricao() : foto.getLegenda(), 8, false, "56675E");
        }
    }

    private XWPFTable tabela(XWPFDocument documento, int linhas, int colunas, String fundo) {
        XWPFTable tabela = documento.createTable(linhas, colunas);
        tabela.setWidth("100%");
        tabela.setTableAlignment(TableRowAlign.CENTER);
        tabela.setCellMargins(100, 120, 100, 120);
        tabela.setTopBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDA);
        tabela.setBottomBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDA);
        tabela.setLeftBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDA);
        tabela.setRightBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDA);
        tabela.setInsideHBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDA);
        tabela.setInsideVBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDA);
        for (XWPFTableRow linha : tabela.getRows()) {
            for (XWPFTableCell celula : linha.getTableCells()) {
                celula.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
                celula.setColor(fundo);
            }
        }
        return tabela;
    }

    private void campo(XWPFTableCell celula, String rotulo, String valor, boolean centralizado) {
        XWPFParagraph p = paragrafoCelula(celula,
                centralizado ? ParagraphAlignment.CENTER : ParagraphAlignment.LEFT);
        texto(p, rotulo.toUpperCase(), 7, false, "708077");
        p.createRun().addBreak();
        String[] partes = valor == null ? new String[] {""} : valor.split("\\n", -1);
        for (int i = 0; i < partes.length; i++) {
            texto(p, partes[i], i == 0 ? 9 : 8, i == 0, i == 0 ? TEXTO : "65756C");
            if (i + 1 < partes.length) p.createRun().addBreak();
        }
    }

    private void metrica(XWPFTableCell celula, Object valor, String rotulo) {
        XWPFParagraph p = paragrafoCelula(celula, ParagraphAlignment.CENTER);
        texto(p, String.valueOf(valor), 16, true, VERDE);
        p.createRun().addBreak();
        texto(p, rotulo, 8, false, "52645A");
    }

    private XWPFParagraph paragrafoCelula(XWPFTableCell celula, ParagraphAlignment alinhamento) {
        XWPFParagraph p = celula.getParagraphs().get(0);
        p.setAlignment(alinhamento);
        p.setSpacingAfter(0);
        p.setSpacingBefore(0);
        return p;
    }

    private XWPFRun texto(XWPFParagraph paragrafo, String valor, int tamanho, boolean negrito, String cor) {
        XWPFRun run = paragrafo.createRun();
        run.setText(valor == null ? "" : valor);
        run.setFontFamily("Arial");
        run.setFontSize(tamanho);
        run.setBold(negrito);
        run.setColor(cor);
        return run;
    }

    private void espacador(XWPFDocument documento, int depois) {
        XWPFParagraph p = documento.createParagraph();
        p.setSpacingAfter(depois);
        p.setSpacingBefore(0);
    }

    private void manterComProximo(XWPFParagraph paragrafo) {
        if (!paragrafo.getCTP().isSetPPr()) paragrafo.getCTP().addNewPPr();
        paragrafo.setKeepNext(true);
    }

    private void adicionarRodape(XWPFDocument documento) {
        XWPFFooter rodape = documento.createFooter(HeaderFooterType.DEFAULT);
        XWPFParagraph p = rodape.createParagraph();
        p.setAlignment(ParagraphAlignment.CENTER);
        texto(p, "Bioterra - Página ", 8, false, "6B776F");
        CTSimpleField pagina = p.getCTP().addNewFldSimple();
        pagina.setInstr("PAGE");
        pagina.addNewR().addNewT().setStringValue("1");
        texto(p, " de ", 8, false, "6B776F");
        CTSimpleField paginas = p.getCTP().addNewFldSimple();
        paginas.setInstr("NUMPAGES");
        paginas.addNewR().addNewT().setStringValue("1");
    }

    private String quantidade(ItemOS item) {
        BigDecimal quantidade = item.getQuantidade();
        if (quantidade == null) return "Não informada";
        String unidade = item.getUnidade() == null ? "" : " " + item.getUnidade();
        return quantidade.stripTrailingZeros().toPlainString() + unidade;
    }

    private byte[] imagem(Foto foto) {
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
                return saida.toByteArray();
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
            if (marcador == 0xe1 && tamanhoSegmento >= 14 && exif(conteudo, inicioSegmento))
                return orientacaoExif(conteudo, inicioSegmento + 6, posicao + tamanhoSegmento);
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

    private int unsigned(byte valor) { return valor & 0xff; }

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
        if (corteLargura / (double) corteAltura > proporcaoDestino)
            corteLargura = (int) Math.round(corteAltura * proporcaoDestino);
        else corteAltura = (int) Math.round(corteLargura / proporcaoDestino);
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
}
