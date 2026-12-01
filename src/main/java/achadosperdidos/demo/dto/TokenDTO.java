package achadosperdidos.demo.dto;

// Dados enviados após o login.
public record TokenDTO(
    String token,
    String tipo
) {}