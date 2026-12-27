package br.com.bioterra.dto;

import br.com.bioterra.model.SituacaoOS;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class RelatorioFiltro {
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate inicio;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fim;
    private Long empreendimentoId;
    private Long contratoId;
    private Long operadorId;
    private Long atividadeId;
    private Long localId;
    private SituacaoOS situacao;

    public LocalDate getInicio() { return inicio; }
    public void setInicio(LocalDate inicio) { this.inicio = inicio; }
    public LocalDate getFim() { return fim; }
    public void setFim(LocalDate fim) { this.fim = fim; }
    public Long getEmpreendimentoId() { return empreendimentoId; }
    public void setEmpreendimentoId(Long empreendimentoId) { this.empreendimentoId = empreendimentoId; }
    public Long getContratoId() { return contratoId; }
    public void setContratoId(Long contratoId) { this.contratoId = contratoId; }
    public Long getOperadorId() { return operadorId; }
    public void setOperadorId(Long operadorId) { this.operadorId = operadorId; }
    public Long getAtividadeId() { return atividadeId; }
    public void setAtividadeId(Long atividadeId) { this.atividadeId = atividadeId; }
    public Long getLocalId() { return localId; }
    public void setLocalId(Long localId) { this.localId = localId; }
    public SituacaoOS getSituacao() { return situacao; }
    public void setSituacao(SituacaoOS situacao) { this.situacao = situacao; }
}
