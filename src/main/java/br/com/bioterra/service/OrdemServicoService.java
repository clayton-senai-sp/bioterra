package br.com.bioterra.service;

import br.com.bioterra.dto.OrdemServicoForm;
import br.com.bioterra.model.Contrato;
import br.com.bioterra.model.OrdemServico;
import br.com.bioterra.model.SituacaoContrato;
import br.com.bioterra.model.SituacaoOS;
import br.com.bioterra.model.Usuario;
import br.com.bioterra.model.PerfilUsuario;
import br.com.bioterra.repository.ContratoRepository;
import br.com.bioterra.repository.FotoRepository;
import br.com.bioterra.repository.ItemOSRepository;
import br.com.bioterra.repository.OrdemServicoRepository;
import br.com.bioterra.repository.UsuarioRepository;
import br.com.bioterra.security.AcessoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class OrdemServicoService {
    private final OrdemServicoRepository repository;
    private final ContratoRepository contratoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ItemOSRepository itemRepository;
    private final FotoRepository fotoRepository;
    private final AcessoService acesso;

    public OrdemServicoService(OrdemServicoRepository repository, ContratoRepository contratoRepository, UsuarioRepository usuarioRepository,
                               ItemOSRepository itemRepository, FotoRepository fotoRepository, AcessoService acesso) {
        this.repository = repository;
        this.contratoRepository = contratoRepository;
        this.usuarioRepository = usuarioRepository;
        this.itemRepository = itemRepository;
        this.fotoRepository = fotoRepository;
        this.acesso = acesso;
    }

    @Transactional(readOnly = true)
    public List<OrdemServico> listar() { return repository.findAllByOrderByIdDesc().stream()
            .filter(ordem -> acesso.podeAcessarContrato(ordem.getContrato().getId())).toList(); }

    @Transactional(readOnly = true)
    public OrdemServico buscar(Long id) {
        OrdemServico ordem = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Ordem de serviço não encontrada: " + id));
        acesso.exigirContrato(ordem.getContrato().getId());
        return ordem;
    }

    @Transactional(readOnly = true)
    public OrdemServicoForm buscarFormulario(Long id) {
        OrdemServico ordem = buscar(id);
        OrdemServicoForm form = new OrdemServicoForm();
        form.setId(ordem.getId());
        form.setContratoId(ordem.getContrato().getId());
        form.setOperadorId(ordem.getOperador().getId());
        form.setDataExecucao(ordem.getDataExecucao());
        form.setObservacao(ordem.getObservacao());
        return form;
    }

    @Transactional
    public OrdemServico salvar(OrdemServicoForm form) {
        OrdemServico ordem = form.getId() == null ? new OrdemServico() : buscar(form.getId());
        if (form.getId() != null && !ordem.isEditavel()) {
            throw new IllegalStateException("Somente ordens abertas ou devolvidas podem ser alteradas.");
        }

        Contrato contrato = contratoRepository.findById(form.getContratoId())
                .orElseThrow(() -> new IllegalArgumentException("Contrato não encontrado."));
        acesso.exigirContrato(contrato.getId());
        Long operadorId = ordem.getId() != null ? ordem.getOperador().getId()
                : (acesso.isOperador() ? acesso.usuarioId() : form.getOperadorId());
        Usuario operador = usuarioRepository.findById(operadorId)
                .orElseThrow(() -> new IllegalArgumentException("Operador não encontrado."));
        if (form.getId() == null && contrato.getSituacao() != SituacaoContrato.ATIVO) {
            throw new IllegalArgumentException("Selecione um contrato ativo.");
        }
        if (!operador.isAtivo()) {
            throw new IllegalArgumentException("Selecione um usuário ativo como operador.");
        }

        ordem.setContrato(contrato);
        ordem.setOperador(operador);
        ordem.setDataExecucao(form.getDataExecucao());
        ordem.setObservacao(normalizarOpcional(form.getObservacao()));
        if (ordem.getId() == null) ordem.setSituacao(SituacaoOS.ABERTA);
        return repository.save(ordem);
    }

    @Transactional
    public void finalizar(Long id) {
        OrdemServico ordem = buscar(id);
        if (!ordem.isEditavel()) throw new IllegalStateException("Somente ordens abertas ou devolvidas podem ser finalizadas.");
        List<br.com.bioterra.model.ItemOS> itens = itemRepository.findAllByOrdemServico_IdOrderByIdDesc(id);
        if (itens.isEmpty()) throw new IllegalStateException("Registre ao menos um serviço realizado antes de finalizar.");
        if (itens.stream().anyMatch(item -> !fotoRepository.existsByItem_Id(item.getId())))
            throw new IllegalStateException("Cada serviço realizado precisa ter pelo menos uma foto.");
        ordem.setSituacao(SituacaoOS.FINALIZADA);
        ordem.setFinalizadaEm(java.time.Instant.now());
        ordem.setRevisadaPor(null); ordem.setRevisadaEm(null);
        repository.save(ordem);
    }

    @Transactional
    public void aprovar(Long id, Long revisorId) {
        OrdemServico ordem = buscar(id);
        if (ordem.getSituacao() != SituacaoOS.FINALIZADA) throw new IllegalStateException("Somente ordens finalizadas podem ser aprovadas.");
        Usuario revisor = buscarRevisor(revisorId);
        ordem.setSituacao(SituacaoOS.APROVADA); ordem.setRevisadaPor(revisor); ordem.setRevisadaEm(java.time.Instant.now());
        fotoRepository.findAllByItem_OrdemServico_IdOrderByIdDesc(id).forEach(foto -> foto.setSituacao(br.com.bioterra.model.SituacaoFoto.APROVADA));
        repository.save(ordem);
    }

    @Transactional
    public void devolver(Long id, Long revisorId, String motivo) {
        OrdemServico ordem = buscar(id);
        if (ordem.getSituacao() != SituacaoOS.FINALIZADA) throw new IllegalStateException("Somente ordens finalizadas podem ser devolvidas.");
        Usuario revisor = buscarRevisor(revisorId);
        ordem.setSituacao(SituacaoOS.DEVOLVIDA); ordem.setRevisadaPor(revisor); ordem.setRevisadaEm(java.time.Instant.now());
        ordem.setFinalizadaEm(null); ordem.setObservacao(acrescentarMotivo(ordem.getObservacao(), "Devolução", motivo));
        fotoRepository.findAllByItem_OrdemServico_IdOrderByIdDesc(id).forEach(foto -> foto.setSituacao(br.com.bioterra.model.SituacaoFoto.PENDENTE));
        repository.save(ordem);
    }

    @Transactional
    public void cancelar(Long id, String motivo) {
        OrdemServico ordem = buscar(id);
        if (!ordem.isEditavel()) throw new IllegalStateException("Somente ordens abertas ou devolvidas podem ser canceladas.");
        ordem.setSituacao(SituacaoOS.CANCELADA); ordem.setObservacao(acrescentarMotivo(ordem.getObservacao(), "Cancelamento", motivo));
        repository.save(ordem);
    }

    private Usuario buscarRevisor(Long id) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Selecione um revisor válido."));
        if (!usuario.isAtivo()) throw new IllegalArgumentException("Selecione um revisor ativo.");
        if (usuario.getPerfil() == PerfilUsuario.OPERADOR) throw new IllegalArgumentException("A revisão deve ser realizada por Gestora ou Administrador.");
        return usuario;
    }

    private String acrescentarMotivo(String atual, String titulo, String motivo) {
        if (motivo == null || motivo.isBlank()) throw new IllegalArgumentException("Informe o motivo.");
        String texto = titulo + ": " + motivo.trim();
        String resultado = atual == null || atual.isBlank() ? texto : atual.trim() + "\n\n" + texto;
        return resultado.length() <= 2000 ? resultado : resultado.substring(0, 2000);
    }

    private String normalizarOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
