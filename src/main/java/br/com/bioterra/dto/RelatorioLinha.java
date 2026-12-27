package br.com.bioterra.dto;

import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.OrdemServico;
import br.com.bioterra.model.Foto;

import java.util.List;

public record RelatorioLinha(
        OrdemServico ordem,
        ItemOS item,
        long totalFotos,
        long fotosAprovadas,
        List<Foto> fotos
) {
    public boolean isTemServico() { return item != null; }
    public boolean isTemFotos() { return !fotos.isEmpty(); }
}
