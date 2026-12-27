package br.com.bioterra.controller;

import br.com.bioterra.model.SituacaoFoto;
import br.com.bioterra.model.SituacaoOS;
import br.com.bioterra.security.AcessoService;
import br.com.bioterra.service.ContratoService;
import br.com.bioterra.service.EmpreendimentoService;
import br.com.bioterra.service.FotoService;
import br.com.bioterra.service.OrdemServicoService;
import br.com.bioterra.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Controller
@RequestMapping("/")
public class IndexController {
    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");
    private final OrdemServicoService ordemService;
    private final FotoService fotoService;
    private final ContratoService contratoService;
    private final EmpreendimentoService empreendimentoService;
    private final UsuarioService usuarioService;
    private final AcessoService acesso;

    public IndexController(OrdemServicoService ordemService, FotoService fotoService,
                           ContratoService contratoService, EmpreendimentoService empreendimentoService,
                           UsuarioService usuarioService, AcessoService acesso) {
        this.ordemService = ordemService;
        this.fotoService = fotoService;
        this.contratoService = contratoService;
        this.empreendimentoService = empreendimentoService;
        this.usuarioService = usuarioService;
        this.acesso = acesso;
    }

    @GetMapping
    public String index(Model model){
        LocalDate hoje = LocalDate.now();
        YearMonth mesAtual = YearMonth.from(hoje);
        var ordens = ordemService.listar();
        var fotos = fotoService.listar();

        model.addAttribute("activePage", "inicio");
        model.addAttribute("dataExtenso", capitalizar(hoje.format(
                DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", PORTUGUES))));
        model.addAttribute("ordensAbertas", ordens.stream().filter(ordem -> ordem.getSituacao() == SituacaoOS.ABERTA
                || ordem.getSituacao() == SituacaoOS.DEVOLVIDA).count());
        model.addAttribute("aguardandoRevisao", ordens.stream().filter(ordem -> ordem.getSituacao() == SituacaoOS.FINALIZADA).count());
        model.addAttribute("fotosPendentes", fotos.stream().filter(foto -> foto.getSituacao() == SituacaoFoto.PENDENTE).count());
        model.addAttribute("aprovadasNoMes", ordens.stream().filter(ordem -> ordem.getSituacao() == SituacaoOS.APROVADA)
                .filter(ordem -> ordem.getRevisadaEmLocal() != null && YearMonth.from(ordem.getRevisadaEmLocal()).equals(mesAtual)).count());
        model.addAttribute("ordensRecentes", ordens.stream().limit(5).toList());
        model.addAttribute("ordensEmAndamento", ordens.stream().filter(ordem -> ordem.isEditavel()).limit(4).toList());
        model.addAttribute("ordensParaRevisar", ordens.stream().filter(ordem -> ordem.getSituacao() == SituacaoOS.FINALIZADA).limit(4).toList());

        if (!acesso.isOperador()) {
            model.addAttribute("contratosAtivos", contratoService.listarAtivos().size());
            model.addAttribute("empreendimentosAtivos", empreendimentoService.listarAtivos().size());
            model.addAttribute("usuariosAtivos", usuarioService.listarAtivos().size());
        }
        return "index";
    }

    private String capitalizar(String texto) {
        return texto == null || texto.isBlank() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
