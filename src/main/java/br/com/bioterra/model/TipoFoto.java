package br.com.bioterra.model;

public enum TipoFoto {
    ANTES("Antes"), DEPOIS("Depois"), GERAL("Geral");
    private final String descricao;
    TipoFoto(String descricao) { this.descricao = descricao; }
    public String getDescricao() { return descricao; }
}
