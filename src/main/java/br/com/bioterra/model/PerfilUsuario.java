package br.com.bioterra.model;

public enum PerfilUsuario {
    OPERADOR("Operador"),
    GESTORA("Gestora"),
    ADMINISTRADOR("Administrador");

    private final String descricao;

    PerfilUsuario(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
