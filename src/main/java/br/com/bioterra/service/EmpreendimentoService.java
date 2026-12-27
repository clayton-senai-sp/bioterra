package br.com.bioterra.service;

import br.com.bioterra.model.Empreendimento;
import br.com.bioterra.repository.EmpreendimentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EmpreendimentoService {
    private final EmpreendimentoRepository repository;

    public EmpreendimentoService(EmpreendimentoRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Empreendimento> listar() { return repository.findAllByOrderByIdDesc(); }

    @Transactional(readOnly = true)
    public List<Empreendimento> listarAtivos() { return repository.findAllByAtivoTrueOrderByNomeAsc(); }

    @Transactional(readOnly = true)
    public Empreendimento buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Empreendimento não encontrado: " + id));
    }

    @Transactional
    public Empreendimento salvar(Empreendimento empreendimento) {
        empreendimento.setNome(empreendimento.getNome().trim());
        empreendimento.setResponsavelNome(empreendimento.getResponsavelNome().trim());
        empreendimento.setResponsavelEmail(empreendimento.getResponsavelEmail().trim().toLowerCase());
        empreendimento.setResponsavelTelefone(empreendimento.getResponsavelTelefone().trim());
        empreendimento.setEndereco(empreendimento.getEndereco().trim());
        return repository.save(empreendimento);
    }
}
