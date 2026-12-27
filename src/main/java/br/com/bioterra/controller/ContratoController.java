package br.com.bioterra.controller;

import br.com.bioterra.model.Contrato;
import br.com.bioterra.model.Empreendimento;
import br.com.bioterra.model.SituacaoContrato;
import br.com.bioterra.service.ContratoService;
import br.com.bioterra.service.EmpreendimentoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/contratos")
public class ContratoController {
    private static final String FORMULARIO = "contratos/formulario";
    private final ContratoService service;
    private final EmpreendimentoService empreendimentoService;

    public ContratoController(ContratoService service, EmpreendimentoService empreendimentoService) {
        this.service = service;
        this.empreendimentoService = empreendimentoService;
    }

    @ModelAttribute
    public void atributosComuns(Model model) {
        model.addAttribute("activePage", "contratos");
        model.addAttribute("situacoes", SituacaoContrato.values());
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("contratos", service.listar());
        return "contratos/listagem";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        Contrato contrato = new Contrato();
        prepararFormulario(model, contrato, "Inserir contrato");
        return FORMULARIO;
    }

    @PostMapping
    public String inserir(@Valid @ModelAttribute Contrato contrato, BindingResult validacao, Model model, RedirectAttributes redirect) {
        validarNumero(contrato, null, validacao);
        validarEmpreendimento(contrato, null, validacao);
        if (validacao.hasErrors()) {
            prepararFormulario(model, contrato, "Inserir contrato");
            return FORMULARIO;
        }
        service.salvar(contrato);
        redirect.addFlashAttribute("mensagem", "Contrato cadastrado com sucesso.");
        return "redirect:/contratos";
    }

    @GetMapping("/{id}")
    public String visualizar(@PathVariable Long id, Model model) {
        model.addAttribute("contrato", service.buscar(id));
        return "contratos/visualizar";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        prepararFormulario(model, service.buscar(id), "Alterar contrato");
        return FORMULARIO;
    }

    @PostMapping("/{id}")
    public String alterar(@PathVariable Long id, @Valid @ModelAttribute Contrato dados, BindingResult validacao, Model model, RedirectAttributes redirect) {
        Contrato existente = service.buscar(id);
        validarNumero(dados, id, validacao);
        validarEmpreendimento(dados, existente, validacao);
        if (validacao.hasErrors()) {
            dados.setId(id);
            prepararFormulario(model, dados, "Alterar contrato");
            return FORMULARIO;
        }
        existente.setEmpreendimento(dados.getEmpreendimento());
        existente.setNumero(dados.getNumero());
        existente.setInicio(dados.getInicio());
        existente.setFim(dados.getFim());
        existente.setServicosPrevistos(dados.getServicosPrevistos());
        existente.setSituacao(dados.getSituacao());
        service.salvar(existente);
        redirect.addFlashAttribute("mensagem", "Contrato atualizado com sucesso.");
        return "redirect:/contratos";
    }

    private void validarNumero(Contrato contrato, Long idAtual, BindingResult validacao) {
        if (!validacao.hasFieldErrors("numero") && service.numeroEmUso(contrato.getNumero(), idAtual)) {
            validacao.rejectValue("numero", "numero.duplicado", "Já existe um contrato com este número.");
        }
    }

    private void validarEmpreendimento(Contrato contrato, Contrato existente, BindingResult validacao) {
        if (validacao.hasFieldErrors("empreendimento") || contrato.getEmpreendimento() == null) return;
        Empreendimento selecionado = empreendimentoService.buscar(contrato.getEmpreendimento().getId());
        boolean mesmoDoContrato = existente != null && existente.getEmpreendimento().getId().equals(selecionado.getId());
        if (!selecionado.isAtivo() && !mesmoDoContrato) {
            validacao.rejectValue("empreendimento", "empreendimento.inativo", "Selecione um empreendimento ativo.");
            return;
        }
        contrato.setEmpreendimento(selecionado);
    }

    private void prepararFormulario(Model model, Contrato contrato, String titulo) {
        List<Empreendimento> empreendimentos = new ArrayList<>(empreendimentoService.listarAtivos());
        if (contrato.getEmpreendimento() != null
                && empreendimentos.stream().noneMatch(item -> item.getId().equals(contrato.getEmpreendimento().getId()))) {
            empreendimentos.add(contrato.getEmpreendimento());
        }
        model.addAttribute("contrato", contrato);
        model.addAttribute("empreendimentos", empreendimentos);
        model.addAttribute("titulo", titulo);
    }
}
