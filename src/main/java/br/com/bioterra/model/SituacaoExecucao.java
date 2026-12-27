package br.com.bioterra.model;

public enum SituacaoExecucao {
    CONCLUIDO("Concluído"),
    PARCIAL("Parcial");

    private final String descricao;

    SituacaoExecucao(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
