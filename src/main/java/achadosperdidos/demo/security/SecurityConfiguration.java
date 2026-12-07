
package achadosperdidos.demo.security;

// Importação do repositório de usuários.
import achadosperdidos.demo.repository.UsuarioRepository;

// Importações de configuração do Spring.
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

// Importações de autenticação.
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

// Importações de segurança HTTP.
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

// Importações para localizar usuários.
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

// Importações para proteção de senhas.
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Importações dos filtros de segurança.
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Importações do CORS.
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    private final SecurityFilter securityFilter;

    public SecurityConfiguration(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http

                // Desativa CSRF.
                .csrf(csrf -> csrf.disable())

                // Configuração CORS.
                .cors(Customizer.withDefaults())

                // Aplicação sem sessões.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Regras de acesso.
                .authorizeHttpRequests(auth -> auth

                        // Páginas e arquivos públicos do Front-end.
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/cadastro.html",
                                "/login.html",
                                "/publicar.html",
                                "/meus-anuncios.html",
                                "/**/*.html",
                                "/css/**",
                                "/js/**",
                                "/assets/**",
                                "/favicon.ico"
                        ).permitAll()

                        // Cadastro, login e documentação públicos.
                        .requestMatchers(
                                "/auth/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Fotos públicas.
                        .requestMatchers(HttpMethod.GET, "/fotos/**").permitAll()

                        // Dados do próprio usuário.
                        .requestMatchers("/usuarios/me").authenticated()

                        // Rotas administrativas.
                        .requestMatchers(
                                "/usuarios",
                                "/usuarios/**"
                        ).hasRole("ADMIN")

                        // Demais rotas exigem autenticação.
                        .anyRequest().authenticated()
                )

                // Tratamento de erros.
                .exceptionHandling(erros -> erros

                        .authenticationEntryPoint((request, response, erro) ->
                                escreverErro(
                                        response,
                                        401,
                                        "Autenticação necessária. Faça login novamente."
                                )
                        )

                        .accessDeniedHandler((request, response, erro) ->
                                escreverErro(
                                        response,
                                        403,
                                        "Você não tem autorização para realizar esta ação."
                                )
                        )
                )

                // Filtro JWT.
                .addFilterBefore(
                        securityFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }

    // Retorna erros em formato JSON.
    private static void escreverErro(
            HttpServletResponse response,
            int status,
            String mensagem
    ) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");

        response.getWriter().write(
                "{\"status\":" + status +
                ",\"mensagem\":\"" + mensagem + "\"}"
        );
    }

    // Configuração CORS.
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.origens}") String[] origens
    ) {

        CorsConfiguration configuracao = new CorsConfiguration();

        configuracao.setAllowedOrigins(Arrays.asList(origens));

        configuracao.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuracao.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource fonte =
                new UrlBasedCorsConfigurationSource();

        fonte.registerCorsConfiguration("/**", configuracao);

        return fonte;
    }

    // Proteção de senhas.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Localização de usuários pelo e-mail.
    @Bean
    public UserDetailsService userDetailsService(
            UsuarioRepository usuarioRepository
    ) {

        return email -> usuarioRepository.findByEmail(email)

                .map(usuario ->
                        User.withUsername(usuario.getEmail())
                                .password(usuario.getSenha())
                                .roles(usuario.getRole().name())
                                .build()
                )

                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuário não encontrado."
                        )
                );
    }

    // Gerenciador de autenticação.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {

        return configuration.getAuthenticationManager();
    }
}
