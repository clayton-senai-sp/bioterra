
package br.com.bioterra.controller;

import br.com.bioterra.dto.OrdemServicoForm;
import br.com.bioterra.model.Contrato;
import br.com.bioterra.model.OrdemServico;
import br.com.bioterra.model.Usuario;
import br.com.bioterra.model.PerfilUsuario;
import br.com.bioterra.service.ContratoService;
import br.com.bioterra.service.ItemOSService;
import br.com.bioterra.service.OrdemServicoService;
import br.com.bioterra.service.UsuarioService;
import br.com.bioterra.security.AcessoService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/ordens-servico")
public class OrdemServicoController {

    private static final String FORMULARIO =
            "ordens-servico/formulario";

    private final OrdemServicoService service;
    private final ContratoService contratoService;
    private final UsuarioService usuarioService;
    private final ItemOSService itemService;
    private final AcessoService acesso;

    public OrdemServicoController(
            OrdemServicoService service,
            ContratoService contratoService,
            UsuarioService usuarioService,
            ItemOSService itemService,
            AcessoService acesso) {

        this.service = service;
        this.contratoService = contratoService;
        this.usuarioService = usuarioService;
        this.itemService = itemService;
        this.acesso = acesso;
    }

    @ModelAttribute
    public void atributosComuns(Model model) {
        model.addAttribute("activePage", "ordens-servico");
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("ordens", service.listar());
        return "ordens-servico/listagem";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        OrdemServicoForm form = new OrdemServicoForm();
        form.setDataExecucao(LocalDate.now());

        if (acesso.isOperador()) {
            form.setOperadorId(acesso.usuarioId());
        }

        prepararFormulario(
                model,
                form,
                "Inserir ordem de serviço"
        );

        return FORMULARIO;
    }

    // CADASTRAR NOVA ORDEM
    @PostMapping
    public String criar(
            @Valid @ModelAttribute("ordem") OrdemServicoForm form,
            BindingResult validacao,
            Model model,
            RedirectAttributes redirect) {

        validar(form, validacao);

        if (validacao.hasErrors()) {
            prepararFormulario(
                    model,
                    form,
                    "Inserir ordem de serviço"
            );
            return FORMULARIO;
        }

        try {
            service.salvar(form);

            redirect.addFlashAttribute(
                    "mensagem",
                    "Ordem de serviço cadastrada com sucesso."
            );

            return "redirect:/ordens-servico";

        } catch (RuntimeException erro) {
            prepararFormulario(
                    model,
                    form,
                    "Inserir ordem de serviço"
            );

            model.addAttribute(
                    "mensagemErro",
                    erro.getMessage()
            );

            return FORMULARIO;
        }
    }

    // FINALIZAR E ENVIAR PARA APROVAÇÃO
    @PostMapping("/{id}/finalizar")
    public String finalizar(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {
            service.finalizar(id);

            redirect.addFlashAttribute(
                    "mensagem",
                    "Ordem enviada para aprovação com sucesso."
            );
        } catch (RuntimeException erro) {
            redirect.addFlashAttribute(
                    "mensagemErro",
                    erro.getMessage() != null
                            ? erro.getMessage()
                            : "Não foi possível finalizar a ordem."
            );
        }

        return "redirect:/ordens-servico/" + id;
    }

    // CONSULTAR ORDEM
    @GetMapping("/{id}")
    public String visualizar(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("ordem", service.buscar(id));
        model.addAttribute(
                "itens",
                itemService.listarPorOrdem(id)
        );

        model.addAttribute(
                "revisores",
                usuarioService.listarAtivos().stream()
                        .filter(usuario ->
                                usuario.getPerfil()
                                        != PerfilUsuario.OPERADOR)
                        .toList()
        );

        return "ordens-servico/visualizar";
    }

    // APROVAR ORDEM
    @PostMapping("/{id}/aprovar")
    public String aprovar(
            @PathVariable Long id,
            @RequestParam Long revisorId,
            RedirectAttributes redirect) {

        try {
            service.aprovar(id, revisorId);

            redirect.addFlashAttribute(
                    "mensagem",
                    "Ordem e evidências aprovadas com sucesso."
            );

        } catch (RuntimeException erro) {
            redirect.addFlashAttribute(
                    "mensagemErro",
                    erro.getMessage()
            );
        }

        return "redirect:/ordens-servico/" + id;
    }

    // DEVOLVER ORDEM PARA CORREÇÃO
    @PostMapping("/{id}/devolver")
    public String devolver(
            @PathVariable Long id,
            @RequestParam Long revisorId,
            @RequestParam String motivo,
            RedirectAttributes redirect) {

        try {
            service.devolver(id, revisorId, motivo);

            redirect.addFlashAttribute(
                    "mensagem",
                    "Ordem devolvida para correção."
            );

        } catch (RuntimeException erro) {
            redirect.addFlashAttribute(
                    "mensagemErro",
                    erro.getMessage()
            );
        }

        return "redirect:/ordens-servico/" + id;
    }

    // CANCELAR ORDEM
    @PostMapping("/{id}/cancelar")
    public String cancelar(
            @PathVariable Long id,
            @RequestParam String motivo,
            RedirectAttributes redirect) {

        try {
            service.cancelar(id, motivo);

            redirect.addFlashAttribute(
                    "mensagem",
                    "Ordem cancelada."
            );

        } catch (RuntimeException erro) {
            redirect.addFlashAttribute(
                    "mensagemErro",
                    erro.getMessage()
            );
        }

        return "redirect:/ordens-servico/" + id;
    }

    // ABRIR FORMULÁRIO DE EDIÇÃO
    @GetMapping("/{id}/editar")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirect) {

        OrdemServico ordem = service.buscar(id);

        if (!ordem.isEditavel()) {
            redirect.addFlashAttribute(
                    "mensagemErro",
                    "Somente ordens abertas ou devolvidas podem ser alteradas."
            );

            return "redirect:/ordens-servico/" + id;
        }

        prepararFormulario(
                model,
                service.buscarFormulario(id),
                "Alterar ordem de serviço"
        );

        return FORMULARIO;
    }

    // SALVAR ALTERAÇÕES DE UMA ORDEM EXISTENTE
    @PostMapping("/{id}")
    public String alterar(
            @PathVariable Long id,
            @Valid @ModelAttribute("ordem") OrdemServicoForm form,
            BindingResult validacao,
            Model model,
            RedirectAttributes redirect) {

        form.setId(id);

        OrdemServico existente = service.buscar(id);

        if (!existente.isEditavel()) {
            redirect.addFlashAttribute(
                    "mensagemErro",
                    "Somente ordens abertas ou devolvidas podem ser alteradas."
            );

            return "redirect:/ordens-servico/" + id;
        }

        validar(form, validacao);

        if (validacao.hasErrors()) {
            prepararFormulario(
                    model,
                    form,
                    "Alterar ordem de serviço"
            );

            return FORMULARIO;
        }

        try {
            service.salvar(form);

            redirect.addFlashAttribute(
                    "mensagem",
                    "Ordem de serviço atualizada com sucesso."
            );

            return "redirect:/ordens-servico";

        } catch (RuntimeException erro) {
            prepararFormulario(
                    model,
                    form,
                    "Alterar ordem de serviço"
            );

            model.addAttribute(
                    "mensagemErro",
                    erro.getMessage()
            );

            return FORMULARIO;
        }
    }

    // VALIDAR DATA E VIGÊNCIA DO CONTRATO
    private void validar(
            OrdemServicoForm form,
            BindingResult validacao) {

        if (form.getContratoId() == null
                || form.getDataExecucao() == null) {
            return;
        }

        try {
            Contrato contrato =
                    contratoService.buscar(form.getContratoId());

            if (form.getDataExecucao().isBefore(
                    contrato.getInicio())
                    || (contrato.getFim() != null
                    && form.getDataExecucao().isAfter(
                    contrato.getFim()))) {

                validacao.rejectValue(
                        "dataExecucao",
                        "data.foraVigencia",
                        "A data do serviço deve estar dentro da vigência do contrato."
                );
            }

        } catch (IllegalArgumentException erro) {
            validacao.rejectValue(
                    "contratoId",
                    "contrato.invalido",
                    "Selecione um contrato válido."
            );
        }
    }

    // PREPARAR DADOS DOS FORMULÁRIOS
    private void prepararFormulario(
            Model model,
            OrdemServicoForm form,
            String titulo) {

        List<Contrato> contratos = new ArrayList<>(
                contratoService.listarAtivos().stream()
                        .filter(contrato ->
                                acesso.podeAcessarContrato(
                                        contrato.getId()))
                        .toList()
        );

        if (form.getContratoId() != null
                && contratos.stream().noneMatch(
                item -> item.getId().equals(
                        form.getContratoId()))) {

            try {
                contratos.add(
                        contratoService.buscar(
                                form.getContratoId())
                );

            } catch (IllegalArgumentException ignored) {
                // Contrato inválido ou indisponível.
            }
        }

        List<Usuario> operadores = new ArrayList<>(
                usuarioService.listarAtivos()
        );

        if (form.getOperadorId() != null
                && operadores.stream().noneMatch(
                item -> item.getId().equals(
                        form.getOperadorId()))) {

            try {
                operadores.add(
                        usuarioService.buscar(
                                form.getOperadorId())
                );

            } catch (IllegalArgumentException ignored) {
                // Usuário inválido ou indisponível.
            }
        }

        model.addAttribute("ordem", form);
        model.addAttribute("contratos", contratos);
        model.addAttribute("operadores", operadores);
        model.addAttribute("titulo", titulo);
    }
}
