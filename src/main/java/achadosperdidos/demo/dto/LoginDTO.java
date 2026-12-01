package achadosperdidos.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Dados necessários para realizar o login.
public record LoginDTO(

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    String email,

    @NotBlank(message = "A senha é obrigatória.")
    String senha

) {}