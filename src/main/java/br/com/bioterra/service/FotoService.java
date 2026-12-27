package br.com.bioterra.service;

import br.com.bioterra.dto.FotoForm;
import br.com.bioterra.model.*;
import br.com.bioterra.repository.FotoRepository;
import br.com.bioterra.repository.FotoConteudoRepository;
import br.com.bioterra.repository.ItemOSRepository;
import br.com.bioterra.security.AcessoService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.ZoneId;
import java.util.List;

@Service
public class FotoService {
    private final FotoRepository repository;
    private final FotoConteudoRepository conteudoRepository;
    private final ItemOSRepository itemRepository;
    private final ArquivoFotoService arquivoService;
    private final AcessoService acesso;

    public FotoService(FotoRepository repository, FotoConteudoRepository conteudoRepository,
                       ItemOSRepository itemRepository, ArquivoFotoService arquivoService, AcessoService acesso) {
        this.repository = repository; this.conteudoRepository = conteudoRepository; this.itemRepository = itemRepository;
        this.arquivoService = arquivoService; this.acesso = acesso;
    }
    @Transactional(readOnly = true) public List<Foto> listar() { return repository.findAllByOrderByIdDesc().stream().filter(this::permitida).toList(); }
    @Transactional(readOnly = true) public List<Foto> listarPorItem(Long itemId) { return repository.findAllByItem_IdOrderByIdDesc(itemId).stream().filter(this::permitida).toList(); }
    @Transactional(readOnly = true) public Foto buscar(Long id) {
        Foto foto = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Foto não encontrada: " + id));
        acesso.exigirContrato(foto.getItem().getOrdemServico().getContrato().getId()); return foto;
    }

    @Transactional(readOnly = true)
    public FotoForm buscarFormulario(Long id) {
        Foto foto = buscar(id); FotoForm form = new FotoForm();
        form.setId(foto.getId()); form.setItemId(foto.getItem().getId()); form.setTipo(foto.getTipo());
        form.setLegenda(foto.getLegenda()); form.setCapturadaEm(foto.getCapturadaEmLocal()); form.setOrigemDataCaptura(foto.getOrigemDataCaptura());
        return form;
    }

    @Transactional
    public Foto salvar(FotoForm form) {
        Foto foto = form.getId() == null ? new Foto() : buscar(form.getId());
        ArquivoFotoService.ArquivoPreparado arquivo = null;
        ItemOS item = itemRepository.findById(form.getItemId()).orElseThrow(() -> new IllegalArgumentException("Serviço realizado não encontrado."));
        acesso.exigirContrato(item.getOrdemServico().getContrato().getId());
        if (!item.getOrdemServico().isEditavel()) throw new IllegalStateException("Fotos só podem ser alteradas em ordens abertas ou devolvidas.");
        if (foto.getId() != null && !foto.getItem().getId().equals(item.getId())) throw new IllegalArgumentException("Não é permitido mover a foto para outro serviço.");
        if (foto.getId() == null) {
            arquivo = arquivoService.preparar(form.getArquivo());
            foto.setArquivoNomeArmazenado(arquivo.nomeArmazenado()); foto.setArquivoNomeOriginal(arquivo.nomeOriginal());
            foto.setConteudoTipo(arquivo.conteudoTipo()); foto.setTamanhoBytes(arquivo.tamanho());
        }
        foto.setItem(item); foto.setTipo(form.getTipo()); foto.setLegenda(normalizar(form.getLegenda()));
        foto.setOrigemDataCaptura(normalizar(form.getOrigemDataCaptura()));
        foto.setCapturadaEm(form.getCapturadaEm() == null ? null : form.getCapturadaEm().atZone(ZoneId.systemDefault()).toInstant());
        foto.setSituacao(SituacaoFoto.PENDENTE);
        Foto salva = repository.save(foto);
        if (arquivo != null) {
            conteudoRepository.save(new FotoConteudo(salva, arquivo.conteudo()));
            arquivoService.salvarCopiaLocal(arquivo);
        }
        return salva;
    }
    @Transactional(readOnly = true)
    public Resource carregarArquivo(Foto foto) {
        return conteudoRepository.findById(foto.getId())
                .<Resource>map(conteudo -> new ByteArrayResource(conteudo.getDados()))
                .orElseGet(() -> arquivoService.carregar(foto.getArquivoNomeArmazenado()));
    }
    private String normalizar(String valor) { return valor == null || valor.isBlank() ? null : valor.trim(); }
    private boolean permitida(Foto foto) { return acesso.podeAcessarContrato(foto.getItem().getOrdemServico().getContrato().getId()); }
}
