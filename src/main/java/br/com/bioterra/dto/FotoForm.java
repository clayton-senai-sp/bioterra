package br.com.bioterra.dto;

import br.com.bioterra.model.TipoFoto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;

public class FotoForm {
    private Long id;
    @NotNull(message = "Informe o serviço realizado.") private Long itemId;
    @NotNull(message = "Informe o tipo da foto.") private TipoFoto tipo = TipoFoto.GERAL;
    @Size(max = 500, message = "A legenda deve ter no máximo 500 caracteres.") private String legenda;
    private MultipartFile arquivo;
    private LocalDateTime capturadaEm;
    @Size(max = 100, message = "A origem da data deve ter no máximo 100 caracteres.") private String origemDataCaptura;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public TipoFoto getTipo() { return tipo; }
    public void setTipo(TipoFoto tipo) { this.tipo = tipo; }
    public String getLegenda() { return legenda; }
    public void setLegenda(String legenda) { this.legenda = legenda; }
    public MultipartFile getArquivo() { return arquivo; }
    public void setArquivo(MultipartFile arquivo) { this.arquivo = arquivo; }
    public LocalDateTime getCapturadaEm() { return capturadaEm; }
    public void setCapturadaEm(LocalDateTime valor) { this.capturadaEm = valor; }
    public String getOrigemDataCaptura() { return origemDataCaptura; }
    public void setOrigemDataCaptura(String valor) { this.origemDataCaptura = valor; }
}
