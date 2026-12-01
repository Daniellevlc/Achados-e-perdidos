
package achadosperdidos.demo.dto;

import achadosperdidos.demo.enums.RoleUsuario;

// Dados públicos apresentados sobre um usuário.
public record UsuarioRespostaDTO(
        Long id,
        String nome,
        String email,
        RoleUsuario role
) {}

