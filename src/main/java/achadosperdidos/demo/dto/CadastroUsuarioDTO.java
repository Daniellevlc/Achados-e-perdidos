package achadosperdidos.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Dados necessários para cadastrar um usuário.
public record CadastroUsuarioDTO(

    @Schema(description = "Nome do usuário", example = "Maria Silva")
    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    String nome,

    @Schema(description = "E-mail único, usado no login", example = "maria@email.com")
    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
    String email,

    // O limite de 72 existe porque o BCrypt só considera os 72 primeiros bytes.
    @Schema(description = "Senha com 8 a 72 caracteres", example = "senha12345")
    @NotBlank(message = "A senha é obrigatória.")
    @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
    String senha

) {}
