package br.com.bioterra.service;

import br.com.bioterra.dto.ItemOSForm;
import br.com.bioterra.model.Atividade;
import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.LocalOperacional;
import br.com.bioterra.model.OrdemServico;
import br.com.bioterra.repository.AtividadeRepository;
import br.com.bioterra.repository.ItemOSRepository;
import br.com.bioterra.repository.LocalOperacionalRepository;
import br.com.bioterra.repository.OrdemServicoRepository;
import br.com.bioterra.security.AcessoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ItemOSService {
    private final ItemOSRepository repository;
    private final OrdemServicoRepository ordemRepository;
    private final AtividadeRepository atividadeRepository;
    private final LocalOperacionalRepository localRepository;
    private final AcessoService acesso;

    public ItemOSService(ItemOSRepository repository, OrdemServicoRepository ordemRepository,
                         AtividadeRepository atividadeRepository, LocalOperacionalRepository localRepository, AcessoService acesso) {
        this.repository = repository;
        this.ordemRepository = ordemRepository;
        this.atividadeRepository = atividadeRepository;
        this.localRepository = localRepository;
        this.acesso = acesso;
    }

    @Transactional(readOnly = true)
    public List<ItemOS> listar() { return repository.findAllByOrderByIdDesc().stream()
            .filter(item -> acesso.podeAcessarContrato(item.getOrdemServico().getContrato().getId())).toList(); }

    @Transactional(readOnly = true)
    public List<ItemOS> listarPorOrdem(Long ordemId) { return repository.findAllByOrdemServico_IdOrderByIdDesc(ordemId).stream()
            .filter(item -> acesso.podeAcessarContrato(item.getOrdemServico().getContrato().getId())).toList(); }

    @Transactional(readOnly = true)
    public ItemOS buscar(Long id) {
        ItemOS item = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Item de serviço não encontrado: " + id));
        acesso.exigirContrato(item.getOrdemServico().getContrato().getId());
        return item;
    }

    @Transactional(readOnly = true)
    public ItemOSForm buscarFormulario(Long id) {
        ItemOS item = buscar(id);
        ItemOSForm form = new ItemOSForm();
        form.setId(item.getId());
        form.setOrdemServicoId(item.getOrdemServico().getId());
        form.setAtividadeId(item.getAtividade().getId());
        form.setLocalId(item.getLocal().getId());
        form.setDescricao(item.getDescricao());
        form.setQuantidade(item.getQuantidade());
        form.setUnidade(item.getUnidade());
        form.setSituacaoExecucao(item.getSituacaoExecucao());
        return form;
    }

    @Transactional
    public ItemOS salvar(ItemOSForm form) {
        ItemOS item = form.getId() == null ? new ItemOS() : buscar(form.getId());
        OrdemServico ordem = ordemRepository.findById(form.getOrdemServicoId())
                .orElseThrow(() -> new IllegalArgumentException("Ordem de serviço não encontrada."));
        acesso.exigirContrato(ordem.getContrato().getId());
        if (!ordem.isEditavel()) {
            throw new IllegalStateException("Os itens só podem ser alterados em ordens abertas ou devolvidas.");
        }
        if (item.getId() != null && !item.getOrdemServico().getId().equals(ordem.getId())) {
            throw new IllegalArgumentException("Não é permitido mover um item para outra ordem de serviço.");
        }

        Atividade atividade = atividadeRepository.findById(form.getAtividadeId())
                .orElseThrow(() -> new IllegalArgumentException("Atividade não encontrada."));
        LocalOperacional local = localRepository.findById(form.getLocalId())
                .orElseThrow(() -> new IllegalArgumentException("Local de trabalho não encontrado."));
        boolean atividadeOriginal = item.getId() != null && item.getAtividade().getId().equals(atividade.getId());
        boolean localOriginal = item.getId() != null && item.getLocal().getId().equals(local.getId());
        if (!atividade.isAtivo() && !atividadeOriginal) throw new IllegalArgumentException("Selecione uma atividade ativa.");
        if (!local.isAtivo() && !localOriginal) throw new IllegalArgumentException("Selecione um local ativo.");
        if (!local.getEmpreendimento().getId().equals(ordem.getContrato().getEmpreendimento().getId())) {
            throw new IllegalArgumentException("O local deve pertencer ao empreendimento do contrato da ordem.");
        }

        item.setOrdemServico(ordem);
        item.setAtividade(atividade);
        item.setLocal(local);
        item.setDescricao(form.getDescricao().trim());
        item.setQuantidade(form.getQuantidade());
        item.setUnidade(normalizarOpcional(form.getUnidade()));
        item.setSituacaoExecucao(form.getSituacaoExecucao());
        return repository.save(item);
    }

    private String normalizarOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
