
package br.com.bioterra.controller;

import br.com.bioterra.model.Empreendimento;
import br.com.bioterra.model.LocalOperacional;
import br.com.bioterra.service.EmpreendimentoService;
import br.com.bioterra.service.LocalOperacionalService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/locais")
public class LocalOperacionalController {

    private static final String FORMULARIO = "locais/formulario";

    private final LocalOperacionalService service;
    private final EmpreendimentoService empreendimentoService;

    public LocalOperacionalController(
            LocalOperacionalService service,
            EmpreendimentoService empreendimentoService) {
        this.service = service;
        this.empreendimentoService = empreendimentoService;
    }

    @ModelAttribute
    public void atributosComuns(Model model) {
        model.addAttribute("activePage", "locais");
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("locais", service.listar());
        return "locais/listagem";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        LocalOperacional local = new LocalOperacional();

        prepararFormulario(model, local, "Inserir local de trabalho");

        return FORMULARIO;
    }

    @PostMapping
    public String inserir(
            @Valid @ModelAttribute("local") LocalOperacional local,
            BindingResult validacao,
            Model model,
            RedirectAttributes redirect) {

        validarEmpreendimento(local, null, validacao);
        validarCodigo(local, null, validacao);

        if (validacao.hasErrors()) {
            prepararFormulario(
                    model,
                    local,
                    "Inserir local de trabalho"
            );

            return FORMULARIO;
        }

        // Salva o local incluindo os campos de endereço,
        // desde que estejam mapeados na entidade.
        service.salvar(local);

        redirect.addFlashAttribute(
                "mensagem",
                "Local de trabalho cadastrado com sucesso."
        );

        return "redirect:/locais";
    }

    @GetMapping("/{id}")
    public String visualizar(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("local", service.buscar(id));

        return "locais/visualizar";
    }

    @GetMapping("/{id}/editar")
    public String editar(
            @PathVariable Long id,
            Model model) {

        prepararFormulario(
                model,
                service.buscar(id),
                "Alterar local de trabalho"
        );

        return FORMULARIO;
    }

    @PostMapping("/{id}")
    public String alterar(
            @PathVariable Long id,
            @Valid @ModelAttribute("local") LocalOperacional dados,
            BindingResult validacao,
            Model model,
            RedirectAttributes redirect) {

        LocalOperacional existente = service.buscar(id);

        validarEmpreendimento(dados, existente, validacao);
        validarCodigo(dados, id, validacao);

        if (validacao.hasErrors()) {
            dados.setId(id);

            prepararFormulario(
                    model,
                    dados,
                    "Alterar local de trabalho"
            );

            return FORMULARIO;
        }

        // Dados existentes
        existente.setEmpreendimento(dados.getEmpreendimento());
        existente.setCodigo(dados.getCodigo());
        existente.setNome(dados.getNome());
        existente.setAtivo(dados.isAtivo());

        // Novos campos de endereço
        existente.setCidade(dados.getCidade());
        existente.setRua(dados.getRua());
        existente.setBairro(dados.getBairro());
        existente.setNumero(dados.getNumero());

        service.salvar(existente);

        redirect.addFlashAttribute(
                "mensagem",
                "Local de trabalho atualizado com sucesso."
        );

        return "redirect:/locais";
    }

    private void validarCodigo(
            LocalOperacional local,
            Long idAtual,
            BindingResult validacao) {

        if (!validacao.hasFieldErrors("codigo")
                && local.getEmpreendimento() != null
                && service.codigoEmUso(
                local.getEmpreendimento().getId(),
                local.getCodigo(),
                idAtual)) {

            validacao.rejectValue(
                    "codigo",
                    "codigo.duplicado",
                    "Este código já está em uso no empreendimento selecionado."
            );
        }
    }

    private void validarEmpreendimento(
            LocalOperacional local,
            LocalOperacional existente,
            BindingResult validacao) {

        if (validacao.hasFieldErrors("empreendimento")
                || local.getEmpreendimento() == null) {
            return;
        }

        Empreendimento selecionado =
                empreendimentoService.buscar(
                        local.getEmpreendimento().getId()
                );

        boolean mesmoDoCadastro =
                existente != null
                        && existente.getEmpreendimento()
                        .getId()
                        .equals(selecionado.getId());

        if (!selecionado.isAtivo() && !mesmoDoCadastro) {
            validacao.rejectValue(
                    "empreendimento",
                    "empreendimento.inativo",
                    "Selecione um empreendimento ativo."
            );

            return;
        }

        local.setEmpreendimento(selecionado);
    }

    private void prepararFormulario(
            Model model,
            LocalOperacional local,
            String titulo) {

        List<Empreendimento> empreendimentos =
                new ArrayList<>(
                        empreendimentoService.listarAtivos()
                );

        if (local.getEmpreendimento() != null
                && empreendimentos.stream().noneMatch(
                item -> item.getId().equals(
                        local.getEmpreendimento().getId()
                ))) {

            empreendimentos.add(local.getEmpreendimento());
        }

        model.addAttribute("local", local);
        model.addAttribute("empreendimentos", empreendimentos);
        model.addAttribute("titulo", titulo);
    }
}
