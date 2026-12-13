package achadosperdidos.demo.dto;

import achadosperdidos.demo.enums.RoleUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

// Dados públicos apresentados sobre um usuário.
public record UsuarioRespostaDTO(

        @Schema(description = "Identificador do usuário", example = "1")
        Long id,

        @Schema(description = "Nome do usuário", example = "Maria Silva")
        String nome,

        @Schema(description = "E-mail do usuário", example = "maria@email.com")
        String email,

        @Schema(description = "Perfil de acesso: USER (comum) ou ADMIN", example = "USER")
        RoleUsuario role

) {}
