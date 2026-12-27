package br.com.bioterra.security;

import br.com.bioterra.model.PerfilUsuario;
import br.com.bioterra.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record UsuarioPrincipal(Long id, String nome, String username, String password,
                               PerfilUsuario perfil, boolean enabled, Set<Long> contratoIds) implements UserDetails {
    public static UsuarioPrincipal de(Usuario usuario) {
        return new UsuarioPrincipal(usuario.getId(), usuario.getNome(), usuario.getLogin(), usuario.getSenhaHash(),
                usuario.getPerfil(), usuario.isAtivo(), usuario.getContratosAutorizados().stream()
                .map(contrato -> contrato.getId()).collect(Collectors.toUnmodifiableSet()));
    }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }
    @Override public String getUsername() { return username; }
    @Override public String getPassword() { return password; }
    @Override public boolean isEnabled() { return enabled; }
}
