package br.com.bioterra.repository;

import br.com.bioterra.model.Atividade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {
    List<Atividade> findAllByOrderByIdDesc();
    List<Atividade> findAllByAtivoTrueOrderByNomeAsc();
}
