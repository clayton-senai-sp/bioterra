package br.com.bioterra.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Entity
@Table(name = "empreendimentos")
public class Empreendimento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome do empreendimento.")
    @Size(max = 140, message = "O nome deve ter no máximo 140 caracteres.")
    @Column(nullable = false, length = 140)
    private String nome;

    @NotBlank(message = "Informe o nome da pessoa responsável.")
    @Size(max = 120, message = "O nome do responsável deve ter no máximo 120 caracteres.")
    @Column(name = "responsavel_nome", nullable = false, length = 120)
    private String responsavelNome;

    @NotBlank(message = "Informe o e-mail da pessoa responsável.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 160, message = "O e-mail deve ter no máximo 160 caracteres.")
    @Column(name = "responsavel_email", nullable = false, length = 160)
    private String responsavelEmail;

    @NotBlank(message = "Informe o telefone da pessoa responsável.")
    @Size(max = 30, message = "O telefone deve ter no máximo 30 caracteres.")
    @Column(name = "responsavel_telefone", nullable = false, length = 30)
    private String responsavelTelefone;

    @NotBlank(message = "Informe o endereço.")
    @Size(max = 240, message = "O endereço deve ter no máximo 240 caracteres.")
    @Column(nullable = false, length = 240)
    private String endereco;

    @DecimalMin(value = "0.01", message = "A área verde deve ser maior que zero.")
    @Column(name = "area_verde_m2", precision = 12, scale = 2)
    private BigDecimal areaVerdeM2;

    @Column(nullable = false)
    private boolean ativo = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getResponsavelNome() { return responsavelNome; }
    public void setResponsavelNome(String responsavelNome) { this.responsavelNome = responsavelNome; }
    public String getResponsavelEmail() { return responsavelEmail; }
    public void setResponsavelEmail(String responsavelEmail) { this.responsavelEmail = responsavelEmail; }
    public String getResponsavelTelefone() { return responsavelTelefone; }
    public void setResponsavelTelefone(String responsavelTelefone) { this.responsavelTelefone = responsavelTelefone; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public BigDecimal getAreaVerdeM2() { return areaVerdeM2; }
    public void setAreaVerdeM2(BigDecimal areaVerdeM2) { this.areaVerdeM2 = areaVerdeM2; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
