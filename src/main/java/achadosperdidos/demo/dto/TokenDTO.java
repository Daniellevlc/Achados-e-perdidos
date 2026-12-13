package achadosperdidos.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Dados enviados após o login.
public record TokenDTO(

    @Schema(description = "Token JWT (válido por 2 horas). Cole somente o token no botão Authorize.",
            example = "eyJhbGciOiJIUzI1NiJ9...")
    String token,

    @Schema(description = "Tipo do token", example = "Bearer")
    String tipo

) {}
