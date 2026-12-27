package br.com.bioterra.model;

public enum SituacaoContrato {
    ATIVO("Ativo"),
    ENCERRADO("Encerrado");

    private final String descricao;

    SituacaoContrato(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
