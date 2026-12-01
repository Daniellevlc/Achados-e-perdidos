
package achadosperdidos.demo.repository;

import achadosperdidos.demo.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Permite realizar operações no banco de dados de usuários.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Procura um usuário pelo e-mail.
    Optional<Usuario> findByEmail(String email);

}

