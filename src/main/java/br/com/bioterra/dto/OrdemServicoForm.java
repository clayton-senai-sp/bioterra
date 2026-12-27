package br.com.bioterra.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class OrdemServicoForm {
    private Long id;

    @NotNull(message = "Selecione o contrato.")
    private Long contratoId;

    @NotNull(message = "Selecione o operador responsável.")
    private Long operadorId;

    @NotNull(message = "Informe a data do serviço.")
    private LocalDate dataExecucao;

    @Size(max = 2000, message = "A observação deve ter no máximo 2000 caracteres.")
    private String observacao;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getContratoId() { return contratoId; }
    public void setContratoId(Long contratoId) { this.contratoId = contratoId; }
    public Long getOperadorId() { return operadorId; }
    public void setOperadorId(Long operadorId) { this.operadorId = operadorId; }
    public LocalDate getDataExecucao() { return dataExecucao; }
    public void setDataExecucao(LocalDate dataExecucao) { this.dataExecucao = dataExecucao; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
