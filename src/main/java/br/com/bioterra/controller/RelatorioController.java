package br.com.bioterra.controller;

import br.com.bioterra.dto.RelatorioFiltro;
import br.com.bioterra.dto.RelatorioResultado;
import br.com.bioterra.model.PerfilUsuario;
import br.com.bioterra.model.SituacaoOS;
import br.com.bioterra.service.AtividadeService;
import br.com.bioterra.service.ContratoService;
import br.com.bioterra.service.EmpreendimentoService;
import br.com.bioterra.service.LocalOperacionalService;
import br.com.bioterra.service.RelatorioService;
import br.com.bioterra.service.RelatorioPdfService;
import br.com.bioterra.service.RelatorioDocxService;
import br.com.bioterra.service.UsuarioService;
import br.com.bioterra.security.UsuarioPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/relatorios")
public class RelatorioController {
    private final RelatorioService relatorioService;
    private final EmpreendimentoService empreendimentoService;
    private final ContratoService contratoService;
    private final UsuarioService usuarioService;
    private final AtividadeService atividadeService;
    private final LocalOperacionalService localService;
    private final RelatorioPdfService relatorioPdfService;
    private final RelatorioDocxService relatorioDocxService;

    public RelatorioController(RelatorioService relatorioService,
                               EmpreendimentoService empreendimentoService,
                               ContratoService contratoService,
                               UsuarioService usuarioService,
                               AtividadeService atividadeService,
                               LocalOperacionalService localService,
                               RelatorioPdfService relatorioPdfService,
                               RelatorioDocxService relatorioDocxService) {
        this.relatorioService = relatorioService;
        this.empreendimentoService = empreendimentoService;
        this.contratoService = contratoService;
        this.usuarioService = usuarioService;
        this.atividadeService = atividadeService;
        this.localService = localService;
        this.relatorioPdfService = relatorioPdfService;
        this.relatorioDocxService = relatorioDocxService;
    }

    @ModelAttribute
    public void atributosComuns(Model model) {
        model.addAttribute("activePage", "relatorios");
        model.addAttribute("empreendimentos", empreendimentoService.listar());
        model.addAttribute("contratos", contratoService.listar());
        model.addAttribute("operadores", usuarioService.listar().stream()
                .filter(usuario -> usuario.getPerfil() == PerfilUsuario.OPERADOR).toList());
        model.addAttribute("atividades", atividadeService.listar());
        model.addAttribute("locais", localService.listar());
        model.addAttribute("situacoes", SituacaoOS.values());
    }

    @GetMapping
    public String relatorio(@ModelAttribute("filtro") RelatorioFiltro filtro, Model model) {
        normalizarPeriodo(filtro);
        adicionarDescricoes(filtro, model);
        model.addAttribute("resultado", gerarComTratamento(filtro, model));
        return "relatorios/index";
    }

    @GetMapping("/impressao")
    public String impressao(@ModelAttribute("filtro") RelatorioFiltro filtro, Model model) {
        normalizarPeriodo(filtro);
        adicionarDescricoes(filtro, model);
        model.addAttribute("resultado", gerarComTratamento(filtro, model));
        return "relatorios/impressao";
    }

    @GetMapping(value = "/ordens.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@ModelAttribute RelatorioFiltro filtro, Authentication authentication) {
        normalizarPeriodo(filtro);
        RelatorioResultado resultado = relatorioService.gerar(filtro);
        String empreendimento = descricaoEmpreendimento(filtro);
        String contrato = descricaoContrato(filtro);
        String emissor = authentication != null && authentication.getPrincipal() instanceof UsuarioPrincipal principal
                ? principal.nome() : authentication == null ? "Usuário" : authentication.getName();
        String nome = "relatorio-bioterra-" + filtro.getInicio() + "-a-" + filtro.getFim() + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nome).build().toString())
                .body(relatorioPdfService.gerar(filtro, resultado, emissor, empreendimento, contrato));
    }

    @GetMapping(value = "/ordens.docx",
            produces = "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    public ResponseEntity<byte[]> docx(@ModelAttribute RelatorioFiltro filtro, Authentication authentication) {
        normalizarPeriodo(filtro);
        RelatorioResultado resultado = relatorioService.gerar(filtro);
        String empreendimento = descricaoEmpreendimento(filtro);
        String contrato = descricaoContrato(filtro);
        String emissor = authentication != null && authentication.getPrincipal() instanceof UsuarioPrincipal principal
                ? principal.nome() : authentication == null ? "Usuário" : authentication.getName();
        String nome = "relatorio-bioterra-" + filtro.getInicio() + "-a-" + filtro.getFim() + ".docx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nome).build().toString())
                .body(relatorioDocxService.gerar(filtro, resultado, emissor, empreendimento, contrato));
    }

    @GetMapping(value = "/ordens.csv", produces = "text/csv")
    public ResponseEntity<byte[]> csv(@ModelAttribute RelatorioFiltro filtro) {
        normalizarPeriodo(filtro);
        String nome = "relatorio-bioterra-" + filtro.getInicio() + "-a-" + filtro.getFim() + ".csv";
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nome).build().toString())
                .body(relatorioService.gerarCsv(filtro));
    }

    private RelatorioResultado gerarComTratamento(RelatorioFiltro filtro, Model model) {
        try {
            return relatorioService.gerar(filtro);
        } catch (IllegalArgumentException erro) {
            model.addAttribute("mensagemErro", erro.getMessage());
            return new RelatorioResultado(List.of(), List.of(), 0, 0, 0, 0, 0, 0, 0, LocalDateTime.now());
        }
    }

    private void normalizarPeriodo(RelatorioFiltro filtro) {
        LocalDate hoje = LocalDate.now();
        if (filtro.getInicio() == null) filtro.setInicio(hoje.withDayOfMonth(1));
        if (filtro.getFim() == null) filtro.setFim(hoje);
    }

    private void adicionarDescricoes(RelatorioFiltro filtro, Model model) {
        model.addAttribute("empreendimentoSelecionado", descricaoEmpreendimento(filtro));
        model.addAttribute("contratoSelecionado", descricaoContrato(filtro));
    }

    private String descricaoEmpreendimento(RelatorioFiltro filtro) {
        return filtro.getEmpreendimentoId() == null ? "Todos os empreendimentos"
                : empreendimentoService.listar().stream()
                .filter(item -> item.getId().equals(filtro.getEmpreendimentoId()))
                .map(item -> item.getNome()).findFirst().orElse("Empreendimento selecionado");
    }

    private String descricaoContrato(RelatorioFiltro filtro) {
        return filtro.getContratoId() == null ? "Todos os contratos"
                : contratoService.listar().stream()
                .filter(item -> item.getId().equals(filtro.getContratoId()))
                .map(item -> item.getNumero()).findFirst().orElse("Contrato selecionado");
    }
}
