package br.com.bioterra.controller;

import br.com.bioterra.dto.FotoForm;
import br.com.bioterra.model.Foto;
import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.TipoFoto;
import br.com.bioterra.service.FotoService;
import br.com.bioterra.service.ItemOSService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/fotos")
public class FotoController {
    private static final String FORMULARIO = "fotos/formulario";
    private final FotoService service;
    private final ItemOSService itemService;
    public FotoController(FotoService service, ItemOSService itemService) { this.service = service; this.itemService = itemService; }

    @ModelAttribute public void comuns(Model model) {
        model.addAttribute("activePage", "ordens-servico"); model.addAttribute("tiposFoto", TipoFoto.values());
    }
    @GetMapping public String listar(Model model) { model.addAttribute("fotos", service.listar()); return "fotos/listagem"; }

    @GetMapping("/novo")
    public String novo(@RequestParam Long itemId, Model model, RedirectAttributes redirect) {
        ItemOS item = itemService.buscar(itemId);
        if (!item.getOrdemServico().isEditavel()) {
            redirect.addFlashAttribute("mensagemErro", "Esta ordem não permite novas fotos."); return "redirect:/itens-os/" + itemId;
        }
        FotoForm form = new FotoForm(); form.setItemId(itemId); preparar(model, form, "Inserir foto de campo"); return FORMULARIO;
    }

    @PostMapping
    public String inserir(@Valid @ModelAttribute("foto") FotoForm form, BindingResult validacao, Model model, RedirectAttributes redirect) {
        if (form.getArquivo() == null || form.getArquivo().isEmpty()) validacao.rejectValue("arquivo", "arquivo.obrigatorio", "Selecione uma foto.");
        validarTipoArquivo(form, validacao);
        if (validacao.hasErrors()) { preparar(model, form, "Inserir foto de campo"); return FORMULARIO; }
        try {
            Foto salva = service.salvar(form); redirect.addFlashAttribute("mensagem", "Foto registrada com sucesso.");
            return "redirect:/itens-os/" + salva.getItem().getId();
        } catch (IllegalArgumentException erro) {
            validacao.rejectValue("arquivo", "arquivo.invalido", erro.getMessage()); preparar(model, form, "Inserir foto de campo"); return FORMULARIO;
        }
    }

    @PostMapping("/registro")
    public String registrarEmCampo(@Valid @ModelAttribute("foto") FotoForm form, BindingResult validacao,
                                   RedirectAttributes redirect) {
        String destino = form.getItemId() == null ? "/ordens-servico" : "/itens-os/" + form.getItemId() + "/registro";
        if (form.getArquivo() == null || form.getArquivo().isEmpty()) {
            validacao.rejectValue("arquivo", "arquivo.obrigatorio", "Tire ou selecione uma foto antes de salvar.");
        }
        validarTipoArquivo(form, validacao);
        if (validacao.hasErrors()) {
            String mensagem = validacao.getAllErrors().getFirst().getDefaultMessage();
            redirect.addFlashAttribute("mensagemErro", mensagem);
            return "redirect:" + destino;
        }
        try {
            service.salvar(form);
            redirect.addFlashAttribute("mensagem", "Foto de " + form.getTipo().getDescricao().toLowerCase() + " salva na galeria.");
        } catch (RuntimeException erro) {
            redirect.addFlashAttribute("mensagemErro", erro.getMessage());
        }
        return "redirect:" + destino;
    }

    @GetMapping("/{id}") public String visualizar(@PathVariable Long id, Model model) { model.addAttribute("foto", service.buscar(id)); return "fotos/visualizar"; }
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Foto foto = service.buscar(id);
        if (!foto.getItem().getOrdemServico().isEditavel()) { redirect.addFlashAttribute("mensagemErro", "Esta foto não pode mais ser alterada."); return "redirect:/fotos/" + id; }
        preparar(model, service.buscarFormulario(id), "Alterar foto de campo"); return FORMULARIO;
    }
    @PostMapping("/{id}")
    public String alterar(@PathVariable Long id, @Valid @ModelAttribute("foto") FotoForm form, BindingResult validacao, Model model, RedirectAttributes redirect) {
        Foto existente = service.buscar(id); form.setId(id); form.setItemId(existente.getItem().getId());
        if (validacao.hasErrors()) { preparar(model, form, "Alterar foto de campo"); return FORMULARIO; }
        Foto salva = service.salvar(form); redirect.addFlashAttribute("mensagem", "Dados da foto atualizados com sucesso.");
        return "redirect:/itens-os/" + salva.getItem().getId();
    }
    @GetMapping("/{id}/arquivo")
    public ResponseEntity<Resource> arquivo(@PathVariable Long id) {
        Foto foto = service.buscar(id); Resource recurso = service.carregarArquivo(foto);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(foto.getConteudoTipo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(foto.getArquivoNomeOriginal()).build().toString())
                .body(recurso);
    }
    private void validarTipoArquivo(FotoForm form, BindingResult validacao) {
        if (form.getArquivo() == null || form.getArquivo().isEmpty()) return;
        String tipo = form.getArquivo().getContentType();
        if (!("image/jpeg".equals(tipo) || "image/png".equals(tipo) || "image/webp".equals(tipo)))
            validacao.rejectValue("arquivo", "arquivo.tipo", "Envie uma imagem JPEG, PNG ou WebP.");
    }
    private void preparar(Model model, FotoForm form, String titulo) {
        model.addAttribute("foto", form); model.addAttribute("item", itemService.buscar(form.getItemId())); model.addAttribute("titulo", titulo);
    }
}
