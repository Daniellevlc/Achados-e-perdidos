package achadosperdidos.demo.dto;

// Formato padrão de todas as respostas de erro da API.
public record ErroRespostaDTO(
    int status,
    String mensagem
) {}
