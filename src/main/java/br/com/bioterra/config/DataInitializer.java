package br.com.bioterra.config;

import br.com.bioterra.model.Foto;
import br.com.bioterra.model.FotoConteudo;
import br.com.bioterra.model.ItemOS;
import br.com.bioterra.model.PerfilUsuario;
import br.com.bioterra.model.SituacaoFoto;
import br.com.bioterra.model.TipoFoto;
import br.com.bioterra.model.Usuario;
import br.com.bioterra.repository.FotoConteudoRepository;
import br.com.bioterra.repository.FotoRepository;
import br.com.bioterra.repository.ItemOSRepository;
import br.com.bioterra.repository.UsuarioRepository;
import br.com.bioterra.service.SenhaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.sql.DataSource;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

@Component
@Order(20)
public class DataInitializer implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(DataInitializer.class);
    private static final String FOTO_MODELO = "exemplo-inicial-evidencia.jpg";
    private static final String SCRIPT_DADOS = "db/dados-exemplo-relatorios.sql";

    private final DataSource dataSource;
    private final UsuarioRepository usuarioRepository;
    private final ItemOSRepository itemOSRepository;
    private final FotoRepository fotoRepository;
    private final FotoConteudoRepository fotoConteudoRepository;
    private final SenhaService senhaService;
    private final boolean habilitado;
    private final String senhaInicial;
    private final Path diretorioUploads;

    public DataInitializer(
            DataSource dataSource,
            UsuarioRepository usuarioRepository,
            ItemOSRepository itemOSRepository,
            FotoRepository fotoRepository,
            FotoConteudoRepository fotoConteudoRepository,
            SenhaService senhaService,
            @Value("${bioterra.dados-iniciais.habilitado:false}") boolean habilitado,
            @Value("${bioterra.dados-iniciais.senha:}") String senhaInicial,
            @Value("${bioterra.upload-dir:uploads/fotos}") String diretorioUploads) {
        this.dataSource = dataSource;
        this.usuarioRepository = usuarioRepository;
        this.itemOSRepository = itemOSRepository;
        this.fotoRepository = fotoRepository;
        this.fotoConteudoRepository = fotoConteudoRepository;
        this.senhaService = senhaService;
        this.habilitado = habilitado;
        this.senhaInicial = senhaInicial;
        this.diretorioUploads = Path.of(diretorioUploads).toAbsolutePath().normalize();
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!habilitado) {
            LOGGER.info("Carga de dados iniciais desabilitada.");
            return;
        }
        if (senhaInicial.isBlank()) {
            throw new IllegalStateException(
                    "Defina BIOTERRA_SENHA_INICIAL antes de habilitar a carga de dados iniciais.");
        }

        garantirUsuario("Administrador", "admin", PerfilUsuario.ADMINISTRADOR);
        garantirUsuario("Operador", "operador", PerfilUsuario.OPERADOR);

        executarScriptDeDados();

        if (fotoConteudoRepository.count() == 0 && criarFotoModelo()) {
            // A segunda execução usa a foto modelo para montar as evidências dos relatórios.
            executarScriptDeDados();
        }

        LOGGER.info("Carga de dados iniciais concluída sem duplicar registros existentes.");
    }

    private void garantirUsuario(String nome, String login, PerfilUsuario perfil) {
        if (usuarioRepository.existsByLoginIgnoreCase(login)) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setLogin(login);
        usuario.setSenhaHash(senhaService.gerarHash(senhaInicial));
        usuario.setPerfil(perfil);
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);
    }

    private void executarScriptDeDados() {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.setSqlScriptEncoding("UTF-8");
        populator.setContinueOnError(false);
        populator.addScript(new ClassPathResource(SCRIPT_DADOS));
        populator.execute(dataSource);
    }

    private boolean criarFotoModelo() {
        if (fotoRepository.existsByArquivoNomeArmazenado(FOTO_MODELO)) {
            return false;
        }

        ItemOS item = itemOSRepository.findAllByOrderByIdDesc().stream().findFirst().orElse(null);
        if (item == null) {
            LOGGER.warn("Não foi possível criar a foto de demonstração porque não existem serviços cadastrados.");
            return false;
        }

        byte[] conteudo = gerarImagemDeDemonstracao();

        Foto foto = new Foto();
        foto.setItem(item);
        foto.setTipo(TipoFoto.GERAL);
        foto.setLegenda("Evidência criada pela carga inicial");
        foto.setArquivoNomeOriginal("evidencia-demonstracao.jpg");
        foto.setArquivoNomeArmazenado(FOTO_MODELO);
        foto.setConteudoTipo("image/jpeg");
        foto.setTamanhoBytes(conteudo.length);
        foto.setCapturadaEm(Instant.now());
        foto.setOrigemDataCaptura("Carga inicial do sistema");
        foto.setSituacao(SituacaoFoto.APROVADA);
        fotoRepository.save(foto);
        fotoConteudoRepository.save(new FotoConteudo(foto, conteudo));

        salvarNoDiretorioDeUploads(conteudo);
        return true;
    }

    private byte[] gerarImagemDeDemonstracao() {
        BufferedImage imagem = new BufferedImage(1200, 675, BufferedImage.TYPE_INT_RGB);
        Graphics2D desenho = imagem.createGraphics();
        desenho.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        desenho.setColor(new Color(29, 91, 57));
        desenho.fillRect(0, 0, imagem.getWidth(), imagem.getHeight());
        desenho.setColor(new Color(238, 245, 234));
        desenho.fillRoundRect(90, 105, 1020, 465, 36, 36);
        desenho.setColor(new Color(29, 91, 57));
        desenho.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 58));
        desenho.drawString("BioTerra", 150, 245);
        desenho.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 38));
        desenho.drawString("Evidência de demonstração", 150, 335);
        desenho.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 28));
        desenho.drawString("Registro criado automaticamente na primeira execução.", 150, 405);
        desenho.dispose();

        try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            if (!ImageIO.write(imagem, "jpg", saida)) {
                throw new IllegalStateException("Não foi possível gerar a imagem de demonstração.");
            }
            return saida.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível gerar a imagem de demonstração.", ex);
        }
    }

    private void salvarNoDiretorioDeUploads(byte[] conteudo) {
        try {
            Files.createDirectories(diretorioUploads);
            Files.write(
                    diretorioUploads.resolve(FOTO_MODELO),
                    conteudo,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException ex) {
            LOGGER.warn("A foto inicial foi salva no banco, mas não pôde ser copiada para {}.", diretorioUploads, ex);
        }
    }
}
