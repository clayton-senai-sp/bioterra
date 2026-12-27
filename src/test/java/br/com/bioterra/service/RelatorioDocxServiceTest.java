package br.com.bioterra.service;

import br.com.bioterra.dto.RelatorioFiltro;
import br.com.bioterra.dto.RelatorioLinha;
import br.com.bioterra.dto.RelatorioResultado;
import br.com.bioterra.model.Atividade;
import br.com.bioterra.model.Contrato;
import br.com.bioterra.model.Empreendimento;
import br.com.bioterra.model.Foto;
import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.LocalOperacional;
import br.com.bioterra.model.OrdemServico;
import br.com.bioterra.model.SituacaoExecucao;
import br.com.bioterra.model.SituacaoFoto;
import br.com.bioterra.model.SituacaoOS;
import br.com.bioterra.model.TipoFoto;
import br.com.bioterra.model.Usuario;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
class RelatorioDocxServiceTest {

    @Test
    void geraDocumentoWordComDadosEFotosSemDependerDoBanco() throws Exception {
        RelatorioDocxService service = new RelatorioDocxService(new FotoServiceArquivoTeste());
        RelatorioFiltro filtro = new RelatorioFiltro();
        filtro.setInicio(LocalDate.of(2026, 10, 1));
        filtro.setFim(LocalDate.of(2026, 10, 31));

        Empreendimento empreendimento = new Empreendimento();
        empreendimento.setNome("Parque Empresarial Horizonte");
        Contrato contrato = new Contrato();
        contrato.setNumero("CTR-2026-014");
        contrato.setEmpreendimento(empreendimento);
        Usuario operador = new Usuario();
        operador.setNome("Marina Operadora");
        Atividade atividade = new Atividade();
        atividade.setNome("Manutenção de canteiros");
        LocalOperacional local = new LocalOperacional();
        local.setNome("Canteiro da entrada principal");

        OrdemServico ordem = new OrdemServico();
        ordem.setId(12L);
        ordem.setContrato(contrato);
        ordem.setOperador(operador);
        ordem.setDataExecucao(LocalDate.of(2026, 10, 14));
        ordem.setSituacao(SituacaoOS.APROVADA);

        ItemOS item = new ItemOS();
        item.setOrdemServico(ordem);
        item.setAtividade(atividade);
        item.setLocal(local);
        item.setDescricao("Poda, retirada de folhas secas e recomposição da cobertura vegetal.");
        item.setQuantidade(new BigDecimal("125.50"));
        item.setUnidade("m²");
        item.setSituacaoExecucao(SituacaoExecucao.CONCLUIDO);

        Foto antes = foto(item, TipoFoto.ANTES, "Situação antes do início do serviço");
        Foto depois = foto(item, TipoFoto.DEPOIS, "Canteiro após a finalização");
        List<Foto> fotos = List.of(antes, depois);
        RelatorioLinha linha = new RelatorioLinha(ordem, item, 2, 2, fotos);
        RelatorioResultado resultado = new RelatorioResultado(
                List.of(linha), fotos, 1, 1, 2, 2, 1, 1, 100,
                LocalDateTime.of(2026, 10, 14, 20, 15));

        byte[] docx = service.gerar(filtro, resultado, "Helena Gestora",
                empreendimento.getNome(), contrato.getNumero());

        assertTrue(docx.length > 2_000);
        assertEquals('P', docx[0]);
        assertEquals('K', docx[1]);
        try (XWPFDocument documento = new XWPFDocument(new ByteArrayInputStream(docx))) {
            assertTrue(documento.getTables().size() >= 6);
            assertTrue(documento.getAllPictures().size() >= 1);
            assertTrue(documento.getTables().stream()
                    .anyMatch(tabela -> tabela.getText().contains("Canteiro da entrada principal")));
        }

        String caminhoPreview = System.getProperty("bioterra.docx.preview");
        if (caminhoPreview != null && !caminhoPreview.isBlank()) {
            Path destino = Path.of(caminhoPreview);
            Files.createDirectories(destino.getParent());
            Files.write(destino, docx);
        }
    }

    private Foto foto(ItemOS item, TipoFoto tipo, String legenda) {
        Foto foto = new Foto();
        foto.setItem(item);
        foto.setTipo(tipo);
        foto.setLegenda(legenda);
        foto.setArquivoNomeOriginal(tipo.name().toLowerCase() + ".jpg");
        foto.setArquivoNomeArmazenado(tipo.name().toLowerCase() + ".jpg");
        foto.setConteudoTipo("image/jpeg");
        foto.setSituacao(SituacaoFoto.APROVADA);
        return foto;
    }

}

class FotoServiceArquivoTeste extends FotoService {
    FotoServiceArquivoTeste() {
        super(null, null, null, null, null);
    }

    @Override
    public Resource carregarArquivo(Foto foto) {
        String arquivo = foto.getTipo() == TipoFoto.ANTES
                ? "uploads/fotos/exemplo-relatorio-os02-antes.jpg"
                : "uploads/fotos/exemplo-relatorio-os02-depois.jpg";
        return new FileSystemResource(arquivo);
    }
}
