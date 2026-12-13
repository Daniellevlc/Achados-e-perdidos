package achadosperdidos.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Formato padrão de todas as respostas de erro da API.
public record ErroRespostaDTO(

    @Schema(description = "Código HTTP do erro", example = "400")
    int status,

    @Schema(description = "Mensagem explicando o erro", example = "A cor é obrigatória.")
    String mensagem

) {}
