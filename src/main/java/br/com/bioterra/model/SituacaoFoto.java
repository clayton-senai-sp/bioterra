package br.com.bioterra.model;

public enum SituacaoFoto {
    PENDENTE("Pendente"), APROVADA("Aprovada");
    private final String descricao;
    SituacaoFoto(String descricao) { this.descricao = descricao; }
    public String getDescricao() { return descricao; }
}
