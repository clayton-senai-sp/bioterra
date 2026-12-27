package br.com.bioterra.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "ordens_servico")
public class OrdemServico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contrato_id", nullable = false)
    private Contrato contrato;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "operador_id", nullable = false)
    private Usuario operador;

    @Column(name = "data_execucao", nullable = false)
    private LocalDate dataExecucao;

    @Column(name = "aberta_em", nullable = false, updatable = false)
    private Instant abertaEm;

    @Column(name = "finalizada_em")
    private Instant finalizadaEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoOS situacao = SituacaoOS.ABERTA;

    @Column(length = 2000)
    private String observacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisada_por_id")
    private Usuario revisadaPor;

    @Column(name = "revisada_em")
    private Instant revisadaEm;

    @PrePersist
    void registrarAbertura() {
        if (abertaEm == null) abertaEm = Instant.now();
        if (situacao == null) situacao = SituacaoOS.ABERTA;
    }

    @Transient
    public boolean isEditavel() {
        return situacao == SituacaoOS.ABERTA || situacao == SituacaoOS.DEVOLVIDA;
    }

    @Transient
    public boolean isAguardandoRevisao() { return situacao == SituacaoOS.FINALIZADA; }

    @Transient
    public LocalDateTime getAbertaEmLocal() {
        return abertaEm == null ? null : LocalDateTime.ofInstant(abertaEm, ZoneId.systemDefault());
    }

    @Transient
    public LocalDateTime getFinalizadaEmLocal() {
        return finalizadaEm == null ? null : LocalDateTime.ofInstant(finalizadaEm, ZoneId.systemDefault());
    }

    @Transient
    public LocalDateTime getRevisadaEmLocal() {
        return revisadaEm == null ? null : LocalDateTime.ofInstant(revisadaEm, ZoneId.systemDefault());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Contrato getContrato() { return contrato; }
    public void setContrato(Contrato contrato) { this.contrato = contrato; }
    public Usuario getOperador() { return operador; }
    public void setOperador(Usuario operador) { this.operador = operador; }
    public LocalDate getDataExecucao() { return dataExecucao; }
    public void setDataExecucao(LocalDate dataExecucao) { this.dataExecucao = dataExecucao; }
    public Instant getAbertaEm() { return abertaEm; }
    public void setAbertaEm(Instant abertaEm) { this.abertaEm = abertaEm; }
    public Instant getFinalizadaEm() { return finalizadaEm; }
    public void setFinalizadaEm(Instant finalizadaEm) { this.finalizadaEm = finalizadaEm; }
    public SituacaoOS getSituacao() { return situacao; }
    public void setSituacao(SituacaoOS situacao) { this.situacao = situacao; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public Usuario getRevisadaPor() { return revisadaPor; }
    public void setRevisadaPor(Usuario revisadaPor) { this.revisadaPor = revisadaPor; }
    public Instant getRevisadaEm() { return revisadaEm; }
    public void setRevisadaEm(Instant revisadaEm) { this.revisadaEm = revisadaEm; }
}
