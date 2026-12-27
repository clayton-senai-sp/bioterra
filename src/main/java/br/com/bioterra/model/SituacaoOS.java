
package br.com.bioterra.model;

public enum SituacaoOS {
    ABERTA("Em desenvolvimento"),
    FINALIZADA("Em aprovação"),
    APROVADA("Finalizado"),
    DEVOLVIDA("Devolvida"),
    CANCELADA("Cancelado");

    private final String descricao;

    SituacaoOS(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
