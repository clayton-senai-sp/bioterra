
package br.com.bioterra.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(
        name = "locais_operacionais",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_local_empreendimento_codigo",
                columnNames = {"empreendimento_id", "codigo"}
        )
)
public class LocalOperacional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Selecione o empreendimento.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empreendimento_id", nullable = false)
    private Empreendimento empreendimento;

    @NotBlank(message = "Informe o código do local.")
    @Size(max = 40, message = "O código deve ter no máximo 40 caracteres.")
    @Column(nullable = false, length = 40)
    private String codigo;

    @NotBlank(message = "Informe o nome do local.")
    @Size(max = 140, message = "O nome deve ter no máximo 140 caracteres.")
    @Column(nullable = false, length = 140)
    private String nome;

    @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres.")
    @Column(length = 100)
    private String cidade;

    @Size(max = 150, message = "A rua deve ter no máximo 150 caracteres.")
    @Column(length = 150)
    private String rua;

    @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres.")
    @Column(length = 100)
    private String bairro;

    @Size(max = 20, message = "O número deve ter no máximo 20 caracteres.")
    @Column(length = 20)
    private String numero;

    @Column(nullable = false)
    private boolean ativo = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Empreendimento getEmpreendimento() {
        return empreendimento;
    }

    public void setEmpreendimento(Empreendimento empreendimento) {
        this.empreendimento = empreendimento;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
