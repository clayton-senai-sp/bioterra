package br.com.bioterra;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfiguracaoAmbienteTest {
    @Test
    void carregaVariaveisDeAmbienteDaHomologacao() {
        StandardEnvironment ambiente = new StandardEnvironment();
        ambiente.getPropertySources().addFirst(new SystemEnvironmentPropertySource("homologacao", Map.ofEntries(
                Map.entry("SPRING_DATASOURCE_URL", "jdbc:mysql://banco:3306/homologacao"),
                Map.entry("SPRING_DATASOURCE_USERNAME", "usuario"),
                Map.entry("SPRING_DATASOURCE_PASSWORD", "senha-banco"),
                Map.entry("SPRING_JPA_SHOW_SQL", "false"),
                Map.entry("SERVER_PORT", "8080"),
                Map.entry("BIOTERRA_UPLOAD_DIR", "/app/uploads/fotos"),
                Map.entry("BIOTERRA_ADMIN_LOGIN", "admin"),
                Map.entry("BIOTERRA_ADMIN_SENHA", "senha-admin"),
                Map.entry("BIOTERRA_ADMIN_NOME", "Administrador"),
                Map.entry("BIOTERRA_OPERADOR_LOGIN", "operador"),
                Map.entry("BIOTERRA_OPERADOR_SENHA", "senha-operador"),
                Map.entry("BIOTERRA_OPERADOR_NOME", "Operador"),
                Map.entry("BIOTERRA_DADOS_INICIAIS", "true"),
                Map.entry("BIOTERRA_SENHA_INICIAL", "senha-inicial")
        )));
        ConfigDataEnvironmentPostProcessor.applyTo(ambiente);

        assertEquals("jdbc:mysql://banco:3306/homologacao", ambiente.getProperty("spring.datasource.url"));
        assertEquals("usuario", ambiente.getProperty("spring.datasource.username"));
        assertEquals("senha-banco", ambiente.getProperty("spring.datasource.password"));
        assertEquals("false", ambiente.getProperty("spring.jpa.show-sql"));
        assertEquals("8080", ambiente.getProperty("server.port"));
        assertEquals("/app/uploads/fotos", ambiente.getProperty("bioterra.upload-dir"));
        assertEquals("admin", ambiente.getProperty("bioterra.admin-inicial.login"));
        assertEquals("senha-admin", ambiente.getProperty("bioterra.admin-inicial.senha"));
        assertEquals("Administrador", ambiente.getProperty("bioterra.admin-inicial.nome"));
        assertEquals("operador", ambiente.getProperty("bioterra.operador-inicial.login"));
        assertEquals("senha-operador", ambiente.getProperty("bioterra.operador-inicial.senha"));
        assertEquals("Operador", ambiente.getProperty("bioterra.operador-inicial.nome"));
        assertEquals("true", ambiente.getProperty("bioterra.dados-iniciais.habilitado"));
        assertEquals("senha-inicial", ambiente.getProperty("bioterra.dados-iniciais.senha"));
    }
}
