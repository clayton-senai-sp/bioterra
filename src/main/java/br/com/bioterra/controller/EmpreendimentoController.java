package br.com.bioterra.controller;

import br.com.bioterra.model.Empreendimento;
import br.com.bioterra.service.EmpreendimentoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/empreendimentos")
public class EmpreendimentoController {
    private static final String FORMULARIO = "empreendimentos/formulario";
    private final EmpreendimentoService service;

    public EmpreendimentoController(EmpreendimentoService service) { this.service = service; }

    @ModelAttribute
    public void atributosComuns(Model model) { model.addAttribute("activePage", "empreendimentos"); }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("empreendimentos", service.listar());
        return "empreendimentos/listagem";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("empreendimento", new Empreendimento());
        model.addAttribute("titulo", "Inserir empreendimento");
        return FORMULARIO;
    }

    @PostMapping
    public String inserir(@Valid @ModelAttribute Empreendimento empreendimento, BindingResult validacao, Model model, RedirectAttributes redirect) {
        if (validacao.hasErrors()) {
            model.addAttribute("titulo", "Inserir empreendimento");
            return FORMULARIO;
        }
        service.salvar(empreendimento);
        redirect.addFlashAttribute("mensagem", "Empreendimento cadastrado com sucesso.");
        return "redirect:/empreendimentos";
    }

    @GetMapping("/{id}")
    public String visualizar(@PathVariable Long id, Model model) {
        model.addAttribute("empreendimento", service.buscar(id));
        return "empreendimentos/visualizar";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("empreendimento", service.buscar(id));
        model.addAttribute("titulo", "Alterar empreendimento");
        return FORMULARIO;
    }

    @PostMapping("/{id}")
    public String alterar(@PathVariable Long id, @Valid @ModelAttribute Empreendimento dados, BindingResult validacao, Model model, RedirectAttributes redirect) {
        if (validacao.hasErrors()) {
            dados.setId(id);
            model.addAttribute("titulo", "Alterar empreendimento");
            return FORMULARIO;
        }
        Empreendimento existente = service.buscar(id);
        existente.setNome(dados.getNome());
        existente.setResponsavelNome(dados.getResponsavelNome());
        existente.setResponsavelEmail(dados.getResponsavelEmail());
        existente.setResponsavelTelefone(dados.getResponsavelTelefone());
        existente.setEndereco(dados.getEndereco());
        existente.setAreaVerdeM2(dados.getAreaVerdeM2());
        existente.setAtivo(dados.isAtivo());
        service.salvar(existente);
        redirect.addFlashAttribute("mensagem", "Empreendimento atualizado com sucesso.");
        return "redirect:/empreendimentos";
    }
}
