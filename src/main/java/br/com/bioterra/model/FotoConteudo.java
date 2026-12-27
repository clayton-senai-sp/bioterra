package br.com.bioterra.model;

import jakarta.persistence.*;

@Entity
@Table(name = "foto_conteudos")
public class FotoConteudo {
    @Id
    @Column(name = "foto_id")
    private Long fotoId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "foto_id", nullable = false)
    private Foto foto;

    @Lob
    @Column(name = "dados", nullable = false, columnDefinition = "LONGBLOB")
    private byte[] dados;

    protected FotoConteudo() { }

    public FotoConteudo(Foto foto, byte[] dados) {
        this.foto = foto;
        this.dados = dados;
    }

    public Long getFotoId() { return fotoId; }
    public Foto getFoto() { return foto; }
    public byte[] getDados() { return dados; }
}
