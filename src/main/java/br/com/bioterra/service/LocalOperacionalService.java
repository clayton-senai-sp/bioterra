package br.com.bioterra.service;

import br.com.bioterra.model.LocalOperacional;
import br.com.bioterra.repository.LocalOperacionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class LocalOperacionalService {
    private final LocalOperacionalRepository repository;

    public LocalOperacionalService(LocalOperacionalRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<LocalOperacional> listar() { return repository.findAllByOrderByIdDesc(); }

    @Transactional(readOnly = true)
    public List<LocalOperacional> listarAtivosDoEmpreendimento(Long empreendimentoId) {
        return repository.findAllByEmpreendimento_IdAndAtivoTrueOrderByNomeAsc(empreendimentoId);
    }

    @Transactional(readOnly = true)
    public LocalOperacional buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Local de trabalho não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public boolean codigoEmUso(Long empreendimentoId, String codigo, Long idAtual) {
        if (empreendimentoId == null || codigo == null) return false;
        String codigoNormalizado = codigo.trim();
        return idAtual == null
                ? repository.existsByEmpreendimento_IdAndCodigoIgnoreCase(empreendimentoId, codigoNormalizado)
                : repository.existsByEmpreendimento_IdAndCodigoIgnoreCaseAndIdNot(empreendimentoId, codigoNormalizado, idAtual);
    }

    @Transactional
    public LocalOperacional salvar(LocalOperacional local) {
        local.setCodigo(local.getCodigo().trim().toUpperCase());
        local.setNome(local.getNome().trim());
        return repository.save(local);
    }
}
