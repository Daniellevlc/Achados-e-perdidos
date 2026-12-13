package achadosperdidos.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Formato padrão de todas as respostas de erro da API.
public record ErroRespostaDTO(

    @Schema(description = "Código HTTP do erro (400, 401, 403, 404, 409, 413 ou 500)")
    int status,

    @Schema(description = "Mensagem explicando o erro")
    String mensagem

) {}
