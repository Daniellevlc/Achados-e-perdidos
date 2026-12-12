package achadosperdidos.demo.dto;

// Importação dos enums utilizados.
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.TipoObjeto;

// Importação das validações.
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// Dados necessários para cadastrar um objeto.
// As fotos são enviadas depois, em POST /objetos/{id}/fotos.
// A regra do local de entrega é validada no ObjetoService.
public record CadastroObjetoDTO(

    @NotBlank(message = "O nome do objeto é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    String nome,

    @NotBlank(message = "A descrição é obrigatória.")
    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
    String descricao,

    @NotBlank(message = "A cor é obrigatória.")
    @Size(max = 255, message = "A cor deve ter no máximo 255 caracteres.")
    String cor,

    @NotBlank(message = "A categoria é obrigatória.")
    @Size(max = 255, message = "A categoria deve ter no máximo 255 caracteres.")
    String categoria,

    @NotNull(message = "O tipo do objeto é obrigatório.")
    TipoObjeto tipo,

    @NotNull(message = "A data da ocorrência é obrigatória.")
    @PastOrPresent(message = "A data da ocorrência não pode estar no futuro.")
    LocalDateTime dataOcorrencia,

    // Obrigatório quando o tipo é ENCONTRADO.
    LocalEntrega localEntrega,

    // Telefone ou @ para contato (obrigatório em todo anúncio).
    @NotBlank(message = "O meio de contato é obrigatório.")
    @Size(max = 255, message = "O meio de contato deve ter no máximo 255 caracteres.")
    String contato

) {}
