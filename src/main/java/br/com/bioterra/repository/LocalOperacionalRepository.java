package br.com.bioterra.repository;

import br.com.bioterra.model.LocalOperacional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LocalOperacionalRepository extends JpaRepository<LocalOperacional, Long> {
    List<LocalOperacional> findAllByOrderByIdDesc();
    List<LocalOperacional> findAllByEmpreendimento_IdAndAtivoTrueOrderByNomeAsc(Long empreendimentoId);
    boolean existsByEmpreendimento_IdAndCodigoIgnoreCase(Long empreendimentoId, String codigo);
    boolean existsByEmpreendimento_IdAndCodigoIgnoreCaseAndIdNot(Long empreendimentoId, String codigo, Long id);
}
