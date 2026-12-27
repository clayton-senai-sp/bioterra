package br.com.bioterra.repository;

import br.com.bioterra.model.Empreendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmpreendimentoRepository extends JpaRepository<Empreendimento, Long> {
    List<Empreendimento> findAllByOrderByIdDesc();
    List<Empreendimento> findAllByAtivoTrueOrderByNomeAsc();
}
