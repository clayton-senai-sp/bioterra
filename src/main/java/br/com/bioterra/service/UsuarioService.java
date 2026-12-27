package br.com.bioterra.service;

import br.com.bioterra.dto.UsuarioForm;
import br.com.bioterra.model.Contrato;
import br.com.bioterra.model.Usuario;
import br.com.bioterra.repository.ContratoRepository;
import br.com.bioterra.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final ContratoRepository contratoRepository;
    private final SenhaService senhaService;

    public UsuarioService(UsuarioRepository repository, ContratoRepository contratoRepository, SenhaService senhaService) {
        this.repository = repository;
        this.contratoRepository = contratoRepository;
        this.senhaService = senhaService;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() { return repository.findAllByOrderByIdDesc(); }

    @Transactional(readOnly = true)
    public List<Usuario> listarAtivos() { return repository.findAllByAtivoTrueOrderByNomeAsc(); }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public UsuarioForm buscarFormulario(Long id) {
        Usuario usuario = buscar(id);
        UsuarioForm form = new UsuarioForm();
        form.setId(usuario.getId());
        form.setNome(usuario.getNome());
        form.setLogin(usuario.getLogin());
        form.setPerfil(usuario.getPerfil());
        form.setAtivo(usuario.isAtivo());
        form.setContratoIds(usuario.getContratosAutorizados().stream().map(Contrato::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new)));
        return form;
    }

    @Transactional(readOnly = true)
    public boolean loginEmUso(String login, Long idAtual) {
        String normalizado = login == null ? "" : login.trim();
        return idAtual == null
                ? repository.existsByLoginIgnoreCase(normalizado)
                : repository.existsByLoginIgnoreCaseAndIdNot(normalizado, idAtual);
    }

    @Transactional
    public Usuario salvar(UsuarioForm form) {
        Usuario usuario = form.getId() == null ? new Usuario() : buscar(form.getId());
        usuario.setNome(form.getNome().trim());
        usuario.setLogin(form.getLogin().trim().toLowerCase());
        usuario.setPerfil(form.getPerfil());
        usuario.setAtivo(form.isAtivo());
        if (form.getSenha() != null && !form.getSenha().isBlank()) {
            usuario.setSenhaHash(senhaService.gerarHash(form.getSenha()));
        }

        List<Contrato> contratos = contratoRepository.findAllById(form.getContratoIds());
        if (contratos.size() != form.getContratoIds().size()) {
            throw new IllegalArgumentException("Um ou mais contratos selecionados não existem.");
        }
        usuario.setContratosAutorizados(new LinkedHashSet<>(contratos));
        return repository.save(usuario);
    }
}
