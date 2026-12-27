package br.com.bioterra.dto;

import br.com.bioterra.model.Foto;

import java.time.LocalDateTime;
import java.util.List;

public record RelatorioResultado(
        List<RelatorioLinha> linhas,
        List<Foto> fotos,
        long totalOrdens,
        long totalServicos,
        long totalFotos,
        long fotosAprovadas,
        long locaisAtendidos,
        long atividadesExecutadas,
        int percentualAprovacao,
        LocalDateTime geradoEm
) {
    public boolean isVazio() { return linhas.isEmpty(); }
    public List<Foto> getFotosPreview() { return fotos.stream().limit(6).toList(); }
}
