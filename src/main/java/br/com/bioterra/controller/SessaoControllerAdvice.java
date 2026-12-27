package br.com.bioterra.controller;

import br.com.bioterra.security.UsuarioPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.Locale;

@ControllerAdvice
public class SessaoControllerAdvice {
    @ModelAttribute("usuarioLogado")
    public UsuarioSessao usuarioLogado(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        if (auth.getPrincipal() instanceof UsuarioPrincipal p) return new UsuarioSessao(p.nome(), p.perfil().getDescricao(), iniciais(p.nome()));
        return new UsuarioSessao(auth.getName(), "Usuário", iniciais(auth.getName()));
    }
    @ModelAttribute("ehOperador") public boolean operador(Authentication auth) { return possui(auth, "ROLE_OPERADOR"); }
    @ModelAttribute("ehGestao") public boolean gestao(Authentication auth) { return possui(auth, "ROLE_GESTORA") || possui(auth, "ROLE_ADMINISTRADOR"); }
    @ModelAttribute("ehAdministrador") public boolean administrador(Authentication auth) { return possui(auth, "ROLE_ADMINISTRADOR"); }
    private boolean possui(Authentication auth, String papel) { return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(papel)); }
    private String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "?";
        String[] partes = nome.trim().toUpperCase(Locale.ROOT).split("\\s+");
        return partes.length == 1 ? partes[0].substring(0, 1) : partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1);
    }
    public record UsuarioSessao(String nome, String perfil, String iniciais) {
        public String primeiroNome() {
            if (nome == null || nome.isBlank()) return "Usuário";
            return nome.trim().split("\\s+")[0];
        }
    }
}
