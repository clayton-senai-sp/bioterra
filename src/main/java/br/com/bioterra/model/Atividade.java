package br.com.bioterra.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "atividades")
public class Atividade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome da atividade.")
    @Size(max = 140, message = "O nome deve ter no máximo 140 caracteres.")
    @Column(nullable = false, length = 140)
    private String nome;

    @NotBlank(message = "Informe a categoria.")
    @Size(max = 100, message = "A categoria deve ter no máximo 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String categoria;

    @NotBlank(message = "Informe a descrição sugerida.")
    @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
    @Column(name = "descricao_padrao", nullable = false, length = 2000)
    private String descricaoPadrao;

    @Size(max = 40, message = "A unidade padrão deve ter no máximo 40 caracteres.")
    @Column(name = "unidade_padrao", length = 40)
    private String unidadePadrao;

    @Column(nullable = false)
    private boolean ativo = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getDescricaoPadrao() { return descricaoPadrao; }
    public void setDescricaoPadrao(String descricaoPadrao) { this.descricaoPadrao = descricaoPadrao; }
    public String getUnidadePadrao() { return unidadePadrao; }
    public void setUnidadePadrao(String unidadePadrao) { this.unidadePadrao = unidadePadrao; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
