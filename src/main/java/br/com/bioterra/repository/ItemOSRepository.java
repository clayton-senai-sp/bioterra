package br.com.bioterra.repository;

import br.com.bioterra.model.ItemOS;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ItemOSRepository extends JpaRepository<ItemOS, Long> {
    @EntityGraph(attributePaths = {"ordemServico", "ordemServico.contrato", "ordemServico.contrato.empreendimento", "atividade", "local"})
    List<ItemOS> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"ordemServico", "ordemServico.contrato", "ordemServico.contrato.empreendimento", "atividade", "local"})
    List<ItemOS> findAllByOrdemServico_IdOrderByIdDesc(Long ordemServicoId);

    @Override
    @EntityGraph(attributePaths = {"ordemServico", "ordemServico.contrato", "ordemServico.contrato.empreendimento", "atividade", "local"})
    Optional<ItemOS> findById(Long id);
}
