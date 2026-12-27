package br.com.bioterra.service;

import br.com.bioterra.model.Contrato;
import br.com.bioterra.model.SituacaoContrato;
import br.com.bioterra.repository.ContratoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;

@Service
public class ContratoService {
    private final ContratoRepository repository;

    public ContratoService(ContratoRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Contrato> listar() { return repository.findAllByOrderByIdDesc(); }

    @Transactional(readOnly = true)
    public List<Contrato> listarAtivos() { return repository.findAllBySituacaoOrderByNumeroAsc(SituacaoContrato.ATIVO); }

    @Transactional(readOnly = true)
    public List<Contrato> buscarTodos(Set<Long> ids) { return repository.findAllById(ids); }

    @Transactional(readOnly = true)
    public Contrato buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Contrato não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public boolean numeroEmUso(String numero, Long idAtual) {
        String numeroNormalizado = numero == null ? "" : numero.trim();
        return idAtual == null
                ? repository.existsByNumeroIgnoreCase(numeroNormalizado)
                : repository.existsByNumeroIgnoreCaseAndIdNot(numeroNormalizado, idAtual);
    }

    @Transactional
    public Contrato salvar(Contrato contrato) {
        contrato.setNumero(contrato.getNumero().trim());
        contrato.setServicosPrevistos(contrato.getServicosPrevistos().trim());
        return repository.save(contrato);
    }
}
