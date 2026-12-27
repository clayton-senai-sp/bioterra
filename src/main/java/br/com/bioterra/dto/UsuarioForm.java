package br.com.bioterra.dto;

import br.com.bioterra.model.PerfilUsuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;

public class UsuarioForm {
    private Long id;

    @NotBlank(message = "Informe o nome do usuário.")
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
    private String nome;

    @NotBlank(message = "Informe o login.")
    @Size(max = 100, message = "O login deve ter no máximo 100 caracteres.")
    private String login;

    @Size(max = 128, message = "A senha deve ter no máximo 128 caracteres.")
    private String senha;

    @NotNull(message = "Selecione o perfil.")
    private PerfilUsuario perfil = PerfilUsuario.OPERADOR;

    private boolean ativo = true;
    private Set<Long> contratoIds = new LinkedHashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public PerfilUsuario getPerfil() { return perfil; }
    public void setPerfil(PerfilUsuario perfil) { this.perfil = perfil; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public Set<Long> getContratoIds() { return contratoIds; }
    public void setContratoIds(Set<Long> contratoIds) { this.contratoIds = contratoIds == null ? new LinkedHashSet<>() : contratoIds; }
}
