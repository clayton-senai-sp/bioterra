package br.com.bioterra;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import br.com.bioterra.model.PerfilUsuario;
import br.com.bioterra.model.Usuario;
import br.com.bioterra.repository.ContratoRepository;
import br.com.bioterra.repository.EmpreendimentoRepository;
import br.com.bioterra.repository.ItemOSRepository;
import br.com.bioterra.repository.OrdemServicoRepository;
import br.com.bioterra.repository.UsuarioRepository;
import br.com.bioterra.service.SenhaService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class BioTerraApplicationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private EmpreendimentoRepository empreendimentoRepository;
    @Autowired private ContratoRepository contratoRepository;
    @Autowired private OrdemServicoRepository ordemServicoRepository;
    @Autowired private ItemOSRepository itemOSRepository;
    @Autowired private SenhaService senhaService;

    @Test
    void contextLoads() {
    }

    @Test
    void carregaDadosFicticiosDeServicosParaApresentacao() {
        assertTrue(empreendimentoRepository.findAll().stream()
                .anyMatch(empreendimento -> empreendimento.getNome().equals("Residencial Jardim das Águas")));
        assertTrue(contratoRepository.existsByNumeroIgnoreCase("BT-2026-002"));
        assertTrue(ordemServicoRepository.findAll().stream()
                .anyMatch(ordem -> ordem.getObservacao() != null
                        && ordem.getObservacao().startsWith("[DADOS-EXEMPLO-RELATORIO:OS02]")));
        assertTrue(itemOSRepository.findAll().stream()
                .anyMatch(item -> item.getDescricao().equals("Adubação dos canteiros da entrada")));
    }

    @Test
    void renderizaPaginaPrincipalDaGestao() throws Exception {
        mockMvc.perform(get("/").with(user("Helena Gestora").roles("GESTORA")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Painel de gestão")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Ordens recentes")));
    }

    @Test
    void renderizaPaginaPrincipalDoOperador() throws Exception {
        mockMvc.perform(get("/").with(user("Marina Operadora").roles("OPERADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Meu trabalho de campo")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Em andamento")));
    }

    @Test
    void renderizaListagemDeOrdensDeServico() throws Exception {
        mockMvc.perform(get("/ordens-servico").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Ordens de serviço")));
    }

    @Test
    void renderizaFormularioDeOrdemDeServico() throws Exception {
        mockMvc.perform(get("/ordens-servico/novo").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Inserir ordem de serviço")));
    }

    @Test
    void renderizaListagemDeServicosRealizados() throws Exception {
        mockMvc.perform(get("/itens-os").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Serviços realizados")));
    }

    @Test
    void renderizaListagemDeFotos() throws Exception {
        mockMvc.perform(get("/fotos").with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Fotos de campo")));
    }

    @Test
    void geraRelatorioOperacionalParaGestao() throws Exception {
        mockMvc.perform(get("/relatorios")
                        .param("inicio", "2026-07-01").param("fim", "2026-10-31")
                        .with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Relatório de serviços prestados")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Serviços do período")));
    }

    @Test
    void exportaRelatorioEmCsv() throws Exception {
        mockMvc.perform(get("/relatorios/ordens.csv")
                        .param("inicio", "2026-07-01").param("fim", "2026-10-31")
                        .with(user("gestora").roles("GESTORA")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("relatorio-bioterra")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Empreendimento")));
    }

    @Test
    void geraArquivoPdfDoRelatorio() throws Exception {
        mockMvc.perform(get("/relatorios/ordens.pdf")
                        .param("inicio", "2026-07-01").param("fim", "2026-10-31")
                        .with(user("gestora").roles("GESTORA")))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("relatorio-bioterra")))
                .andExpect(resultado -> assertArrayEquals("%PDF".getBytes(),
                        java.util.Arrays.copyOf(resultado.getResponse().getContentAsByteArray(), 4)));
    }

    @Test
    void geraArquivoWordDoRelatorio() throws Exception {
        mockMvc.perform(get("/relatorios/ordens.docx")
                        .param("inicio", "2026-07-01").param("fim", "2026-10-31")
                        .with(user("gestora").roles("GESTORA")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("relatorio-bioterra")))
                .andExpect(resultado -> assertArrayEquals(new byte[] {'P', 'K'},
                        java.util.Arrays.copyOf(resultado.getResponse().getContentAsByteArray(), 2)));
    }

    @Test
    void operadorNaoAcessaRelatoriosGerenciais() throws Exception {
        mockMvc.perform(get("/relatorios").with(user("operador").roles("OPERADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void exigeAutenticacaoNasPaginasProtegidas() throws Exception {
        mockMvc.perform(get("/ordens-servico"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void operadorNaoAcessaGestaoDeUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios").with(user("operador").roles("OPERADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void autenticaAdministradorComSenhaPbkdf2() throws Exception {
        Usuario admin = new Usuario();
        admin.setNome("Administrador de teste"); admin.setLogin("admin-teste-seguranca");
        admin.setSenhaHash(senhaService.gerarHash("SenhaTeste123")); admin.setPerfil(PerfilUsuario.ADMINISTRADOR); admin.setAtivo(true);
        usuarioRepository.saveAndFlush(admin);

        mockMvc.perform(formLogin("/login").userParameter("login").passwordParam("senha")
                        .user("admin-teste-seguranca").password("SenhaTeste123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

}
