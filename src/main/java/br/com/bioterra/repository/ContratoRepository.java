package br.com.bioterra.repository;

import br.com.bioterra.model.Contrato;
import br.com.bioterra.model.SituacaoContrato;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {
    List<Contrato> findAllByOrderByIdDesc();
    List<Contrato> findAllBySituacaoOrderByNumeroAsc(SituacaoContrato situacao);
    boolean existsByNumeroIgnoreCase(String numero);
    boolean existsByNumeroIgnoreCaseAndIdNot(String numero, Long id);
}
