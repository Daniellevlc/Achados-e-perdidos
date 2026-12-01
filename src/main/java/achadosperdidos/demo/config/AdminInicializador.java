package achadosperdidos.demo.config;

import achadosperdidos.demo.entity.Usuario;
import achadosperdidos.demo.enums.RoleUsuario;
import achadosperdidos.demo.repository.UsuarioRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

// Cria o primeiro administrador quando a aplicação inicia.
// Os dados vêm das variáveis de ambiente ADMIN_EMAIL, ADMIN_SENHA e ADMIN_NOME.
// Se o e-mail ou a senha não forem informados, nada é criado.
@Component
public class AdminInicializador implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(AdminInicializador.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String nome;
    private final String email;
    private final String senha;

    public AdminInicializador(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.nome}") String nome,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.senha}") String senha
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {

        if (email.isBlank() || senha.isBlank()) {
            log.info("ADMIN_EMAIL/ADMIN_SENHA não informados: nenhum admin criado.");
            return;
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.findByEmail(emailNormalizado).isPresent()) {
            return;
        }

        Usuario admin = new Usuario();
        admin.setNome(nome);
        admin.setEmail(emailNormalizado);
        admin.setSenha(passwordEncoder.encode(senha));
        admin.setRole(RoleUsuario.ADMIN);

        usuarioRepository.save(admin);

        log.info("Administrador {} criado.", emailNormalizado);
    }
}
