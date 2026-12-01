package achadosperdidos.demo.service;

import achadosperdidos.demo.dto.CadastroUsuarioDTO;
import achadosperdidos.demo.dto.LoginDTO;
import achadosperdidos.demo.dto.TokenDTO;
import achadosperdidos.demo.entity.Usuario;
import achadosperdidos.demo.enums.RoleUsuario;
import achadosperdidos.demo.exception.RegraNegocioException;
import achadosperdidos.demo.repository.UsuarioRepository;
import achadosperdidos.demo.security.TokenService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            TokenService tokenService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    // Realiza o cadastro de um usuário comum e já devolve um token.
    public TokenDTO cadastrar(CadastroUsuarioDTO dados) {

        String email = dados.email().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new RegraNegocioException("Este e-mail já está cadastrado.");
        }

        Usuario usuario = new Usuario();

        usuario.setNome(dados.nome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(dados.senha()));
        usuario.setRole(RoleUsuario.USER);

        usuarioRepository.save(usuario);

        return new TokenDTO(tokenService.gerarToken(usuario), "Bearer");
    }

    // Realiza o login de um usuário.
    public TokenDTO login(LoginDTO dados) {

        String email = dados.email().trim().toLowerCase(Locale.ROOT);

        // Lança AuthenticationException se o e-mail ou a senha estiverem errados.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, dados.senha())
        );

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException("Credenciais inválidas.")
                );

        return new TokenDTO(tokenService.gerarToken(usuario), "Bearer");
    }
}
