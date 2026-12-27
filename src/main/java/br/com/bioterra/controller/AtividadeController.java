package br.com.bioterra.controller;

import br.com.bioterra.model.Atividade;
import br.com.bioterra.service.AtividadeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/atividades")
public class AtividadeController {
    private static final String FORMULARIO = "atividades/formulario";
    private final AtividadeService service;

    public AtividadeController(AtividadeService service) { this.service = service; }

    @ModelAttribute
    public void atributosComuns(Model model) { model.addAttribute("activePage", "atividades"); }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("atividades", service.listar());
        return "atividades/listagem";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("atividade", new Atividade());
        model.addAttribute("titulo", "Inserir atividade");
        return FORMULARIO;
    }

    @PostMapping
    public String inserir(@Valid @ModelAttribute Atividade atividade, BindingResult validacao, Model model, RedirectAttributes redirect) {
        if (validacao.hasErrors()) {
            model.addAttribute("titulo", "Inserir atividade");
            return FORMULARIO;
        }
        service.salvar(atividade);
        redirect.addFlashAttribute("mensagem", "Atividade cadastrada com sucesso.");
        return "redirect:/atividades";
    }

    @GetMapping("/{id}")
    public String visualizar(@PathVariable Long id, Model model) {
        model.addAttribute("atividade", service.buscar(id));
        return "atividades/visualizar";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("atividade", service.buscar(id));
        model.addAttribute("titulo", "Alterar atividade");
        return FORMULARIO;
    }

    @PostMapping("/{id}")
    public String alterar(@PathVariable Long id, @Valid @ModelAttribute Atividade dados, BindingResult validacao, Model model, RedirectAttributes redirect) {
        if (validacao.hasErrors()) {
            dados.setId(id);
            model.addAttribute("titulo", "Alterar atividade");
            return FORMULARIO;
        }
        Atividade existente = service.buscar(id);
        existente.setNome(dados.getNome());
        existente.setCategoria(dados.getCategoria());
        existente.setDescricaoPadrao(dados.getDescricaoPadrao());
        existente.setUnidadePadrao(dados.getUnidadePadrao());
        existente.setAtivo(dados.isAtivo());
        service.salvar(existente);
        redirect.addFlashAttribute("mensagem", "Atividade atualizada com sucesso.");
        return "redirect:/atividades";
    }
}
