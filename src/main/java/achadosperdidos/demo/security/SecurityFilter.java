
package achadosperdidos.demo.security;

// Importação do repositório de usuários.
import achadosperdidos.demo.repository.UsuarioRepository;

// Importações do JWT.
import io.jsonwebtoken.JwtException;

// Importações do Servlet.
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Importações de autenticação e segurança.
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

// Importação do Spring.
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// Verifica o token enviado nas requisições.
@Component
public class SecurityFilter extends OncePerRequestFilter {

    // Serviços e repositórios utilizados pelo filtro.
    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    // Injeta as dependências pelo construtor.
    public SecurityFilter(
            TokenService tokenService,
            UsuarioRepository usuarioRepository
    ) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    // Executa a validação do token em cada requisição protegida.
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Obtém o cabeçalho de autorização.
        String cabecalho = request.getHeader("Authorization");

        // Verifica se existe um token Bearer.
        if (cabecalho != null && cabecalho.startsWith("Bearer ")) {

            // Extrai o token do cabeçalho.
            String token = cabecalho.substring(7);

            try {

                // Obtém o e-mail armazenado no token.
                String email = tokenService.getSubject(token);

                // Verifica se o usuário ainda não está autenticado.
                if (email != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                    // Procura o usuário no banco de dados.
                    usuarioRepository.findByEmail(email).ifPresent(usuario -> {

                        // Define a função do usuário.
                        var autoridades = List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + usuario.getRole().name()
                                )
                        );

                        // Cria a autenticação.
                        var autenticacao =
                                new UsernamePasswordAuthenticationToken(
                                        usuario.getEmail(),
                                        null,
                                        autoridades
                                );

                        // Registra os detalhes da requisição.
                        autenticacao.setDetails(
                                new WebAuthenticationDetailsSource()
                                        .buildDetails(request)
                        );

                        // Salva a autenticação no contexto de segurança.
                        SecurityContextHolder.getContext()
                                .setAuthentication(autenticacao);
                    });
                }

            } catch (JwtException | IllegalArgumentException erro) {

                // Limpa o contexto caso o token seja inválido.
                SecurityContextHolder.clearContext();
            }
        }

        // Continua a execução da requisição.
        filterChain.doFilter(request, response);
    }

    // Ignora as rotas públicas de autenticação e documentação.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String caminho = request.getServletPath();

        return caminho.startsWith("/auth/")
                || caminho.startsWith("/swagger-ui/")
                || caminho.equals("/swagger-ui.html")
                || caminho.startsWith("/v3/api-docs");
    }
}
