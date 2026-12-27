package br.com.bioterra.repository;

import br.com.bioterra.model.OrdemServico;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {
    @EntityGraph(attributePaths = {"contrato", "contrato.empreendimento", "operador", "revisadaPor"})
    List<OrdemServico> findAllByOrderByIdDesc();

    @Override
    @EntityGraph(attributePaths = {"contrato", "contrato.empreendimento", "operador", "revisadaPor"})
    Optional<OrdemServico> findById(Long id);
}
