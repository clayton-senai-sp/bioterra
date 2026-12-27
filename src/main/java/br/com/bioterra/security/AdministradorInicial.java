package br.com.bioterra.security;

import br.com.bioterra.model.PerfilUsuario;
import br.com.bioterra.model.Usuario;
import br.com.bioterra.repository.UsuarioRepository;
import br.com.bioterra.service.SenhaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class AdministradorInicial implements ApplicationRunner {
    private final UsuarioRepository usuarioRepository;
    private final SenhaService senhaService;
    private final String login;
    private final String senha;
    private final String nome;

    public AdministradorInicial(
            UsuarioRepository usuarioRepository,
            SenhaService senhaService,
            @Value("${bioterra.admin-inicial.login:}") String login,
            @Value("${bioterra.admin-inicial.senha:}") String senha,
            @Value("${bioterra.admin-inicial.nome:Administrador}") String nome) {
        this.usuarioRepository = usuarioRepository;
        this.senhaService = senhaService;
        this.login = login;
        this.senha = senha;
        this.nome = nome;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (login.isBlank() || senha.isBlank() || usuarioRepository.findByLoginIgnoreCase(login.trim()).isPresent()) {
            return;
        }

        Usuario administrador = new Usuario();
        administrador.setNome(nome.isBlank() ? "Administrador" : nome.trim());
        administrador.setLogin(login.trim());
        administrador.setSenhaHash(senhaService.gerarHash(senha));
        administrador.setPerfil(PerfilUsuario.ADMINISTRADOR);
        administrador.setAtivo(true);
        usuarioRepository.save(administrador);
    }
}
