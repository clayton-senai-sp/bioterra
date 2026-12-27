package br.com.bioterra.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@Service
public class ArquivoFotoService {
    private static final Map<String, String> EXTENSOES = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");
    private final Path diretorio;

    public ArquivoFotoService(@Value("${bioterra.upload-dir:uploads/fotos}") String diretorio) {
        this.diretorio = Paths.get(diretorio).toAbsolutePath().normalize();
        try { Files.createDirectories(this.diretorio); }
        catch (IOException erro) { throw new IllegalStateException("Não foi possível preparar o diretório de fotos.", erro); }
    }

    public ArquivoPreparado preparar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) throw new IllegalArgumentException("Selecione uma foto.");
        String tipo = arquivo.getContentType();
        String extensao = EXTENSOES.get(tipo);
        if (extensao == null) throw new IllegalArgumentException("Envie uma imagem JPEG, PNG ou WebP.");
        byte[] conteudo;
        try { conteudo = arquivo.getBytes(); }
        catch (IOException erro) { throw new IllegalStateException("Não foi possível ler a foto.", erro); }
        if (!assinaturaValida(tipo, conteudo)) throw new IllegalArgumentException("O conteúdo do arquivo não corresponde a uma imagem válida.");
        String nome = UUID.randomUUID() + extensao;
        String original = Paths.get(arquivo.getOriginalFilename() == null ? "foto" + extensao : arquivo.getOriginalFilename()).getFileName().toString();
        return new ArquivoPreparado(nome, original, tipo, arquivo.getSize(), conteudo);
    }

    public void salvarCopiaLocal(ArquivoPreparado arquivo) {
        Path destino = diretorio.resolve(arquivo.nomeArmazenado()).normalize();
        if (!destino.getParent().equals(diretorio)) throw new IllegalArgumentException("Nome de arquivo inválido.");
        try {
            Files.write(destino, arquivo.conteudo(), StandardOpenOption.CREATE_NEW);
        } catch (IOException erro) {
            throw new IllegalStateException("Não foi possível armazenar a cópia local da foto.", erro);
        }
    }

    private boolean assinaturaValida(String tipo, byte[] dados) {
        if ("image/jpeg".equals(tipo)) return dados.length >= 3 && (dados[0] & 0xff) == 0xff && (dados[1] & 0xff) == 0xd8 && (dados[2] & 0xff) == 0xff;
        if ("image/png".equals(tipo)) return dados.length >= 8 && (dados[0] & 0xff) == 0x89 && dados[1] == 'P' && dados[2] == 'N' && dados[3] == 'G';
        return dados.length >= 12 && dados[0] == 'R' && dados[1] == 'I' && dados[2] == 'F' && dados[3] == 'F'
                && dados[8] == 'W' && dados[9] == 'E' && dados[10] == 'B' && dados[11] == 'P';
    }

    public Resource carregar(String nome) {
        try {
            Path arquivo = diretorio.resolve(nome).normalize();
            if (!arquivo.getParent().equals(diretorio)) throw new IllegalArgumentException("Arquivo inválido.");
            Resource recurso = new UrlResource(arquivo.toUri());
            if (!recurso.exists() || !recurso.isReadable()) throw new IllegalArgumentException("Arquivo de foto não encontrado.");
            return recurso;
        } catch (IOException erro) { throw new IllegalStateException("Não foi possível ler a foto.", erro); }
    }

    public record ArquivoPreparado(String nomeArmazenado, String nomeOriginal, String conteudoTipo,
                                   long tamanho, byte[] conteudo) { }
}
