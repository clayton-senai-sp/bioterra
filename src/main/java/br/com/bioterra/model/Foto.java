package br.com.bioterra.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "fotos")
public class Foto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_os_id", nullable = false)
    private ItemOS item;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoFoto tipo;

    @Column(length = 500)
    private String legenda;

    @Column(name = "arquivo_nome_original", nullable = false, length = 255)
    private String arquivoNomeOriginal;

    @Column(name = "arquivo_nome_armazenado", nullable = false, length = 100, unique = true)
    private String arquivoNomeArmazenado;

    @Column(name = "conteudo_tipo", nullable = false, length = 60)
    private String conteudoTipo;

    @Column(name = "tamanho_bytes", nullable = false)
    private long tamanhoBytes;

    @Column(name = "capturada_em")
    private Instant capturadaEm;

    @Column(name = "origem_data_captura", length = 100)
    private String origemDataCaptura;

    @Column(name = "enviada_em", nullable = false, updatable = false)
    private Instant enviadaEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoFoto situacao = SituacaoFoto.PENDENTE;

    @PrePersist void registrarEnvio() {
        if (enviadaEm == null) enviadaEm = Instant.now();
        if (situacao == null) situacao = SituacaoFoto.PENDENTE;
    }

    @Transient public LocalDateTime getCapturadaEmLocal() {
        return capturadaEm == null ? null : LocalDateTime.ofInstant(capturadaEm, ZoneId.systemDefault());
    }
    @Transient public LocalDateTime getEnviadaEmLocal() {
        return enviadaEm == null ? null : LocalDateTime.ofInstant(enviadaEm, ZoneId.systemDefault());
    }

    public Long getId() { return id; }
    public ItemOS getItem() { return item; }
    public void setItem(ItemOS item) { this.item = item; }
    public TipoFoto getTipo() { return tipo; }
    public void setTipo(TipoFoto tipo) { this.tipo = tipo; }
    public String getLegenda() { return legenda; }
    public void setLegenda(String legenda) { this.legenda = legenda; }
    public String getArquivoNomeOriginal() { return arquivoNomeOriginal; }
    public void setArquivoNomeOriginal(String valor) { this.arquivoNomeOriginal = valor; }
    public String getArquivoNomeArmazenado() { return arquivoNomeArmazenado; }
    public void setArquivoNomeArmazenado(String valor) { this.arquivoNomeArmazenado = valor; }
    public String getConteudoTipo() { return conteudoTipo; }
    public void setConteudoTipo(String valor) { this.conteudoTipo = valor; }
    public long getTamanhoBytes() { return tamanhoBytes; }
    public void setTamanhoBytes(long valor) { this.tamanhoBytes = valor; }
    public Instant getCapturadaEm() { return capturadaEm; }
    public void setCapturadaEm(Instant valor) { this.capturadaEm = valor; }
    public String getOrigemDataCaptura() { return origemDataCaptura; }
    public void setOrigemDataCaptura(String valor) { this.origemDataCaptura = valor; }
    public Instant getEnviadaEm() { return enviadaEm; }
    public SituacaoFoto getSituacao() { return situacao; }
    public void setSituacao(SituacaoFoto situacao) { this.situacao = situacao; }
}
