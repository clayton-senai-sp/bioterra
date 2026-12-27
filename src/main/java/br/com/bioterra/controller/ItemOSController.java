package br.com.bioterra.controller;

import br.com.bioterra.dto.ItemOSForm;
import br.com.bioterra.model.Atividade;
import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.LocalOperacional;
import br.com.bioterra.model.OrdemServico;
import br.com.bioterra.model.SituacaoExecucao;
import br.com.bioterra.model.TipoFoto;
import br.com.bioterra.service.AtividadeService;
import br.com.bioterra.service.ItemOSService;
import br.com.bioterra.service.FotoService;
import br.com.bioterra.service.LocalOperacionalService;
import br.com.bioterra.service.OrdemServicoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/itens-os")
public class ItemOSController {
    private static final String FORMULARIO = "itens-os/formulario";
    private final ItemOSService service;
    private final OrdemServicoService ordemService;
    private final AtividadeService atividadeService;
    private final LocalOperacionalService localService;
    private final FotoService fotoService;

    public ItemOSController(ItemOSService service, OrdemServicoService ordemService,
                            AtividadeService atividadeService, LocalOperacionalService localService, FotoService fotoService) {
        this.service = service;
        this.ordemService = ordemService;
        this.atividadeService = atividadeService;
        this.localService = localService;
        this.fotoService = fotoService;
    }

    @ModelAttribute
    public void atributosComuns(Model model) {
        model.addAttribute("activePage", "ordens-servico");
        model.addAttribute("situacoesExecucao", SituacaoExecucao.values());
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("itens", service.listar());
        return "itens-os/listagem";
    }

    @GetMapping("/novo")
    public String novo(@RequestParam Long ordemId, Model model, RedirectAttributes redirect) {
        OrdemServico ordem = ordemService.buscar(ordemId);
        if (!ordem.isEditavel()) {
            redirect.addFlashAttribute("mensagemErro", "Esta ordem não permite a inclusão de novos itens.");
            return "redirect:/ordens-servico/" + ordemId;
        }
        ItemOSForm form = new ItemOSForm();
        form.setOrdemServicoId(ordemId);
        prepararFormulario(model, form, "Inserir serviço realizado");
        return FORMULARIO;
    }

    @PostMapping
    public String inserir(@Valid @ModelAttribute("item") ItemOSForm form, BindingResult validacao,
                          Model model, RedirectAttributes redirect) {
        validar(form, validacao);
        if (validacao.hasErrors()) {
            prepararFormulario(model, form, "Inserir serviço realizado");
            return FORMULARIO;
        }
        ItemOS salvo = service.salvar(form);
        redirect.addFlashAttribute("mensagem", "Serviço realizado registrado com sucesso.");
        return "redirect:/ordens-servico/" + salvo.getOrdemServico().getId();
    }

    @GetMapping("/{id}")
    public String visualizar(@PathVariable Long id, Model model) {
        model.addAttribute("item", service.buscar(id));
        model.addAttribute("fotos", fotoService.listarPorItem(id));
        return "itens-os/visualizar";
    }

    @GetMapping("/{id}/registro")
    public String registrarEmCampo(@PathVariable Long id, Model model) {
        ItemOS item = service.buscar(id);
        var fotos = fotoService.listarPorItem(id);
        model.addAttribute("item", item);
        model.addAttribute("fotosAntes", fotos.stream().filter(foto -> foto.getTipo() == TipoFoto.ANTES).toList());
        model.addAttribute("fotosDepois", fotos.stream().filter(foto -> foto.getTipo() == TipoFoto.DEPOIS).toList());
        model.addAttribute("fotosGerais", fotos.stream().filter(foto -> foto.getTipo() == TipoFoto.GERAL).toList());
        return "itens-os/registro-operador";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        ItemOS item = service.buscar(id);
        if (!item.getOrdemServico().isEditavel()) {
            redirect.addFlashAttribute("mensagemErro", "Os itens desta ordem não podem mais ser alterados.");
            return "redirect:/itens-os/" + id;
        }
        prepararFormulario(model, service.buscarFormulario(id), "Alterar serviço realizado");
        return FORMULARIO;
    }

    @PostMapping("/{id}")
    public String alterar(@PathVariable Long id, @Valid @ModelAttribute("item") ItemOSForm form,
                          BindingResult validacao, Model model, RedirectAttributes redirect) {
        ItemOS existente = service.buscar(id);
        form.setId(id);
        form.setOrdemServicoId(existente.getOrdemServico().getId());
        if (!existente.getOrdemServico().isEditavel()) {
            redirect.addFlashAttribute("mensagemErro", "Os itens desta ordem não podem mais ser alterados.");
            return "redirect:/itens-os/" + id;
        }
        validar(form, validacao);
        if (validacao.hasErrors()) {
            prepararFormulario(model, form, "Alterar serviço realizado");
            return FORMULARIO;
        }
        ItemOS salvo = service.salvar(form);
        redirect.addFlashAttribute("mensagem", "Serviço realizado atualizado com sucesso.");
        return "redirect:/ordens-servico/" + salvo.getOrdemServico().getId();
    }

    private void validar(ItemOSForm form, BindingResult validacao) {
        boolean temQuantidade = form.getQuantidade() != null;
        boolean temUnidade = form.getUnidade() != null && !form.getUnidade().isBlank();
        if (temQuantidade && !temUnidade) {
            validacao.rejectValue("unidade", "unidade.obrigatoria", "Informe a unidade da quantidade realizada.");
        } else if (!temQuantidade && temUnidade) {
            validacao.rejectValue("quantidade", "quantidade.obrigatoria", "Informe a quantidade correspondente à unidade.");
        }
        if (form.getOrdemServicoId() == null || form.getLocalId() == null) return;
        try {
            OrdemServico ordem = ordemService.buscar(form.getOrdemServicoId());
            LocalOperacional local = localService.buscar(form.getLocalId());
            if (!local.getEmpreendimento().getId().equals(ordem.getContrato().getEmpreendimento().getId())) {
                validacao.rejectValue("localId", "local.empreendimento", "Selecione um local do empreendimento atendido pela ordem.");
            }
        } catch (IllegalArgumentException erro) {
            validacao.rejectValue("localId", "local.invalido", "Selecione um local válido.");
        }
    }

    private void prepararFormulario(Model model, ItemOSForm form, String titulo) {
        OrdemServico ordem = ordemService.buscar(form.getOrdemServicoId());
        List<Atividade> atividades = new ArrayList<>(atividadeService.listarAtivas());
        if (form.getAtividadeId() != null && atividades.stream().noneMatch(item -> item.getId().equals(form.getAtividadeId()))) {
            try { atividades.add(atividadeService.buscar(form.getAtividadeId())); } catch (IllegalArgumentException ignored) { }
        }
        Long empreendimentoId = ordem.getContrato().getEmpreendimento().getId();
        List<LocalOperacional> locais = new ArrayList<>(localService.listarAtivosDoEmpreendimento(empreendimentoId));
        if (form.getLocalId() != null && locais.stream().noneMatch(item -> item.getId().equals(form.getLocalId()))) {
            try {
                LocalOperacional selecionado = localService.buscar(form.getLocalId());
                if (selecionado.getEmpreendimento().getId().equals(empreendimentoId)) locais.add(selecionado);
            } catch (IllegalArgumentException ignored) { }
        }
        model.addAttribute("item", form);
        model.addAttribute("ordem", ordem);
        model.addAttribute("atividades", atividades);
        model.addAttribute("locais", locais);
        model.addAttribute("titulo", titulo);
    }
}
