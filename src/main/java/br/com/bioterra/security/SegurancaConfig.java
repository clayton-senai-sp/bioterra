package br.com.bioterra.security;

import br.com.bioterra.service.SenhaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SegurancaConfig {
    @Bean
    PasswordEncoder passwordEncoder(SenhaService senhas) {
        return new PasswordEncoder() {
            @Override public String encode(CharSequence rawPassword) { return senhas.gerarHash(rawPassword.toString()); }
            @Override public boolean matches(CharSequence rawPassword, String encodedPassword) { return senhas.confere(rawPassword.toString(), encodedPassword); }
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/assets/**", "/error").permitAll()
                .requestMatchers("/").authenticated()
                .requestMatchers("/usuarios/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/relatorios/**").hasAnyRole("GESTORA", "ADMINISTRADOR")
                .requestMatchers("/empreendimentos/**", "/contratos/**", "/locais/**", "/atividades/**")
                    .hasAnyRole("GESTORA", "ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/ordens-servico/*/aprovar", "/ordens-servico/*/devolver")
                    .hasAnyRole("GESTORA", "ADMINISTRADOR")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
                    .usernameParameter("login").passwordParameter("senha")
                    .defaultSuccessUrl("/", true)
                    .failureUrl("/login?erro").permitAll())
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?saiu")
                    .invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/acesso-negado"));
        return http.build();
    }

}
