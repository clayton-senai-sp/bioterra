package br.com.bioterra.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "itens_os")
public class ItemOS {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atividade_id", nullable = false)
    private Atividade atividade;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private LocalOperacional local;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Column(precision = 12, scale = 2)
    private BigDecimal quantidade;

    @Column(length = 40)
    private String unidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_execucao", nullable = false, length = 20)
    private SituacaoExecucao situacaoExecucao = SituacaoExecucao.CONCLUIDO;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public OrdemServico getOrdemServico() { return ordemServico; }
    public void setOrdemServico(OrdemServico ordemServico) { this.ordemServico = ordemServico; }
    public Atividade getAtividade() { return atividade; }
    public void setAtividade(Atividade atividade) { this.atividade = atividade; }
    public LocalOperacional getLocal() { return local; }
    public void setLocal(LocalOperacional local) { this.local = local; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }
    public SituacaoExecucao getSituacaoExecucao() { return situacaoExecucao; }
    public void setSituacaoExecucao(SituacaoExecucao situacaoExecucao) { this.situacaoExecucao = situacaoExecucao; }
}
