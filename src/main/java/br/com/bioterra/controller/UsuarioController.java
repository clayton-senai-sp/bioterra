package br.com.bioterra.controller;

import br.com.bioterra.dto.UsuarioForm;
import br.com.bioterra.model.Contrato;
import br.com.bioterra.model.PerfilUsuario;
import br.com.bioterra.service.ContratoService;
import br.com.bioterra.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private static final String FORMULARIO = "usuarios/formulario";
    private final UsuarioService service;
    private final ContratoService contratoService;

    public UsuarioController(UsuarioService service, ContratoService contratoService) {
        this.service = service;
        this.contratoService = contratoService;
    }

    @ModelAttribute
    public void atributosComuns(Model model) {
        model.addAttribute("activePage", "usuarios");
        model.addAttribute("perfis", PerfilUsuario.values());
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", service.listar());
        return "usuarios/listagem";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        prepararFormulario(model, new UsuarioForm(), "Inserir usuário");
        return FORMULARIO;
    }

    @PostMapping
    public String inserir(@Valid @ModelAttribute("usuario") UsuarioForm form, BindingResult validacao, Model model, RedirectAttributes redirect) {
        validar(form, null, validacao);
        if (validacao.hasErrors()) {
            prepararFormulario(model, form, "Inserir usuário");
            return FORMULARIO;
        }
        service.salvar(form);
        redirect.addFlashAttribute("mensagem", "Usuário cadastrado com sucesso.");
        return "redirect:/usuarios";
    }

    @GetMapping("/{id}")
    public String visualizar(@PathVariable Long id, Model model) {
        model.addAttribute("usuario", service.buscar(id));
        return "usuarios/visualizar";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        prepararFormulario(model, service.buscarFormulario(id), "Alterar usuário");
        return FORMULARIO;
    }

    @PostMapping("/{id}")
    public String alterar(@PathVariable Long id, @Valid @ModelAttribute("usuario") UsuarioForm form, BindingResult validacao, Model model, RedirectAttributes redirect) {
        form.setId(id);
        validar(form, id, validacao);
        if (validacao.hasErrors()) {
            prepararFormulario(model, form, "Alterar usuário");
            return FORMULARIO;
        }
        service.salvar(form);
        redirect.addFlashAttribute("mensagem", "Usuário atualizado com sucesso.");
        return "redirect:/usuarios";
    }

    private void validar(UsuarioForm form, Long idAtual, BindingResult validacao) {
        if (!validacao.hasFieldErrors("login") && service.loginEmUso(form.getLogin(), idAtual)) {
            validacao.rejectValue("login", "login.duplicado", "Este login já está em uso.");
        }
        boolean novaSenha = form.getSenha() != null && !form.getSenha().isBlank();
        if (idAtual == null && !novaSenha) {
            validacao.rejectValue("senha", "senha.obrigatoria", "Informe a senha de acesso.");
        } else if (novaSenha && form.getSenha().length() < 8) {
            validacao.rejectValue("senha", "senha.curta", "A senha deve ter pelo menos 8 caracteres.");
        }
    }

    private void prepararFormulario(Model model, UsuarioForm form, String titulo) {
        List<Contrato> contratos = new ArrayList<>(contratoService.listarAtivos());
        if (!form.getContratoIds().isEmpty()) {
            for (Contrato selecionado : contratoService.buscarTodos(form.getContratoIds())) {
                if (contratos.stream().noneMatch(item -> item.getId().equals(selecionado.getId()))) {
                    contratos.add(selecionado);
                }
            }
        }
        model.addAttribute("usuario", form);
        model.addAttribute("contratos", contratos);
        model.addAttribute("titulo", titulo);
    }
}
