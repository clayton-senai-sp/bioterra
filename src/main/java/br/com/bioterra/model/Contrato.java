package br.com.bioterra.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Entity
@Table(name = "contratos", uniqueConstraints = @UniqueConstraint(name = "uk_contrato_numero", columnNames = "numero"))
public class Contrato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Selecione o empreendimento.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empreendimento_id", nullable = false)
    private Empreendimento empreendimento;

    @NotBlank(message = "Informe o número do contrato.")
    @Size(max = 60, message = "O número deve ter no máximo 60 caracteres.")
    @Column(nullable = false, length = 60, unique = true)
    private String numero;

    @NotNull(message = "Informe o início da vigência.")
    @Column(nullable = false)
    private LocalDate inicio;

    private LocalDate fim;

    @NotBlank(message = "Informe os serviços previstos.")
    @Size(max = 3000, message = "Os serviços previstos devem ter no máximo 3000 caracteres.")
    @Column(name = "servicos_previstos", nullable = false, length = 3000)
    private String servicosPrevistos;

    @NotNull(message = "Informe a situação do contrato.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoContrato situacao = SituacaoContrato.ATIVO;

    @AssertTrue(message = "O fim da vigência não pode ser anterior ao início.")
    public boolean isPeriodoValido() {
        return inicio == null || fim == null || !fim.isBefore(inicio);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Empreendimento getEmpreendimento() { return empreendimento; }
    public void setEmpreendimento(Empreendimento empreendimento) { this.empreendimento = empreendimento; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getInicio() { return inicio; }
    public void setInicio(LocalDate inicio) { this.inicio = inicio; }
    public LocalDate getFim() { return fim; }
    public void setFim(LocalDate fim) { this.fim = fim; }
    public String getServicosPrevistos() { return servicosPrevistos; }
    public void setServicosPrevistos(String servicosPrevistos) { this.servicosPrevistos = servicosPrevistos; }
    public SituacaoContrato getSituacao() { return situacao; }
    public void setSituacao(SituacaoContrato situacao) { this.situacao = situacao; }
}
