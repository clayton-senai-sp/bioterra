package br.com.bioterra.dto;

import br.com.bioterra.model.SituacaoExecucao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class ItemOSForm {
    private Long id;

    @NotNull(message = "Informe a ordem de serviço.")
    private Long ordemServicoId;

    @NotNull(message = "Selecione a atividade.")
    private Long atividadeId;

    @NotNull(message = "Selecione o local de trabalho.")
    private Long localId;

    @NotBlank(message = "Descreva o que foi realizado.")
    @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
    private String descricao;

    @DecimalMin(value = "0.01", message = "A quantidade deve ser maior que zero.")
    private BigDecimal quantidade;

    @Size(max = 40, message = "A unidade deve ter no máximo 40 caracteres.")
    private String unidade;

    @NotNull(message = "Informe o resultado do serviço.")
    private SituacaoExecucao situacaoExecucao = SituacaoExecucao.CONCLUIDO;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrdemServicoId() { return ordemServicoId; }
    public void setOrdemServicoId(Long ordemServicoId) { this.ordemServicoId = ordemServicoId; }
    public Long getAtividadeId() { return atividadeId; }
    public void setAtividadeId(Long atividadeId) { this.atividadeId = atividadeId; }
    public Long getLocalId() { return localId; }
    public void setLocalId(Long localId) { this.localId = localId; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }
    public SituacaoExecucao getSituacaoExecucao() { return situacaoExecucao; }
    public void setSituacaoExecucao(SituacaoExecucao situacaoExecucao) { this.situacaoExecucao = situacaoExecucao; }
}
