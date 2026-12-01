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

// Define as configurações de segurança da aplicação.
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    // Filtro responsável por validar os tokens JWT.
    private final SecurityFilter securityFilter;

    public SecurityConfiguration(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    // Configura as regras de acesso da API.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http

                // Desativa CSRF, pois a API utiliza autenticação por token.
                .csrf(csrf -> csrf.disable())

                // Libera o front-end (configurado em app.cors.origens).
                .cors(Customizer.withDefaults())

                // Não mantém sessões no servidor.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Define quais rotas podem ser acessadas.
                .authorizeHttpRequests(auth -> auth

                        // Rotas públicas de cadastro, login e documentação.
                        .requestMatchers(
                                "/auth/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Fotos públicas, para funcionarem em tags <img>.
                        .requestMatchers(HttpMethod.GET, "/fotos/**").permitAll()

                        // Qualquer usuário logado pode ver os próprios dados.
                        .requestMatchers("/usuarios/me").authenticated()

                        // As demais rotas de usuários exigem administrador.
                        .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")

                        // Todas as demais rotas exigem autenticação.
                        .anyRequest().authenticated()
                )

                // Respostas de erro de segurança no mesmo formato JSON da API.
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

                // Executa o filtro JWT antes do filtro padrão de autenticação.
                .addFilterBefore(
                        securityFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }

    // Escreve um erro em JSON: { "status": 401, "mensagem": "..." }.
    private static void escreverErro(
            HttpServletResponse response,
            int status,
            String mensagem
    ) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                "{\"status\":" + status + ",\"mensagem\":\"" + mensagem + "\"}"
        );
    }

    // Define quais origens (front-ends) podem chamar a API.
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

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", configuracao);

        return fonte;
    }

    // Define o algoritmo utilizado para proteger as senhas.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Localiza o usuário pelo e-mail durante o login.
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
                        new UsernameNotFoundException("Usuário não encontrado.")
                );
    }

    // Disponibiliza o gerenciador de autenticação.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {

        return configuration.getAuthenticationManager();
    }
}
