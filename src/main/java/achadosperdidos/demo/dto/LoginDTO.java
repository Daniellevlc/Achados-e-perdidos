package achadosperdidos.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Dados necessários para realizar o login.
public record LoginDTO(

    @Schema(description = "E-mail cadastrado", example = "maria@email.com")
    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    String email,

    @Schema(description = "Senha da conta", example = "senha12345")
    @NotBlank(message = "A senha é obrigatória.")
    String senha

) {}
