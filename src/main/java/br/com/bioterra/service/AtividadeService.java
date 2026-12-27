package br.com.bioterra.service;

import br.com.bioterra.model.Atividade;
import br.com.bioterra.repository.AtividadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AtividadeService {
    private final AtividadeRepository repository;

    public AtividadeService(AtividadeRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Atividade> listar() { return repository.findAllByOrderByIdDesc(); }

    @Transactional(readOnly = true)
    public List<Atividade> listarAtivas() { return repository.findAllByAtivoTrueOrderByNomeAsc(); }

    @Transactional(readOnly = true)
    public Atividade buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Atividade não encontrada: " + id));
    }

    @Transactional
    public Atividade salvar(Atividade atividade) {
        atividade.setNome(atividade.getNome().trim());
        atividade.setCategoria(atividade.getCategoria().trim());
        atividade.setDescricaoPadrao(atividade.getDescricaoPadrao().trim());
        if (atividade.getUnidadePadrao() != null) {
            String unidade = atividade.getUnidadePadrao().trim();
            atividade.setUnidadePadrao(unidade.isEmpty() ? null : unidade);
        }
        return repository.save(atividade);
    }
}
