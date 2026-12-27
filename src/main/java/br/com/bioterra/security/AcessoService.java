package br.com.bioterra.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AcessoService {
    public boolean isOperador() { return temPapel("ROLE_OPERADOR"); }
    public boolean isAdministrador() { return temPapel("ROLE_ADMINISTRADOR"); }
    public boolean isGestao() { return isAdministrador() || temPapel("ROLE_GESTORA"); }
    public Long usuarioId() { return principal() == null ? null : principal().id(); }
    public boolean podeAcessarContrato(Long contratoId) {
        if (!isOperador()) return true;
        UsuarioPrincipal principal = principal();
        return principal != null && principal.contratoIds().contains(contratoId);
    }
    public void exigirContrato(Long contratoId) {
        if (!podeAcessarContrato(contratoId)) throw new AccessDeniedException("Você não possui acesso a este contrato.");
    }
    private boolean temPapel(String papel) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(papel));
    }
    private UsuarioPrincipal principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof UsuarioPrincipal usuario ? usuario : null;
    }
}
