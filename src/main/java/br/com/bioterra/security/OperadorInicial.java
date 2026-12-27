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
@Order(11)
public class OperadorInicial implements ApplicationRunner {
    private final UsuarioRepository usuarioRepository;
    private final SenhaService senhaService;
    private final String login;
    private final String senha;
    private final String nome;

    public OperadorInicial(
            UsuarioRepository usuarioRepository,
            SenhaService senhaService,
            @Value("${bioterra.operador-inicial.login:}") String login,
            @Value("${bioterra.operador-inicial.senha:}") String senha,
            @Value("${bioterra.operador-inicial.nome:Operador}") String nome) {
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

        Usuario operador = new Usuario();
        operador.setNome(nome.isBlank() ? "Operador" : nome.trim());
        operador.setLogin(login.trim());
        operador.setSenhaHash(senhaService.gerarHash(senha));
        operador.setPerfil(PerfilUsuario.OPERADOR);
        operador.setAtivo(true);
        usuarioRepository.save(operador);
    }
}
