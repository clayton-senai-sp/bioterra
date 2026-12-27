package br.com.bioterra.repository;

import br.com.bioterra.model.Foto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FotoRepository extends JpaRepository<Foto, Long> {
    @EntityGraph(attributePaths = {"item", "item.atividade", "item.local", "item.ordemServico", "item.ordemServico.contrato"})
    List<Foto> findAllByOrderByIdDesc();
    @EntityGraph(attributePaths = {"item", "item.atividade", "item.local", "item.ordemServico", "item.ordemServico.contrato"})
    List<Foto> findAllByItem_IdOrderByIdDesc(Long itemId);
    @EntityGraph(attributePaths = {"item", "item.atividade", "item.local", "item.ordemServico", "item.ordemServico.contrato"})
    List<Foto> findAllByItem_OrdemServico_IdOrderByIdDesc(Long ordemId);
    boolean existsByItem_Id(Long itemId);
    boolean existsByArquivoNomeArmazenado(String arquivoNomeArmazenado);
    @Override
    @EntityGraph(attributePaths = {"item", "item.atividade", "item.local", "item.ordemServico", "item.ordemServico.contrato"})
    Optional<Foto> findById(Long id);
}
