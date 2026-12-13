package achadosperdidos.demo.dto;

// Importação dos enums utilizados.
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.TipoObjeto;

// Importação das validações e da documentação.
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// Dados necessários para cadastrar um objeto.
// As fotos são enviadas depois, em POST /objetos/{id}/fotos.
// A regra do local de entrega é validada no ObjetoService.
public record CadastroObjetoDTO(

    @Schema(description = "Nome do objeto", example = "Mochila azul")
    @NotBlank(message = "O nome do objeto é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    String nome,

    @Schema(description = "Descrição detalhada (até 1000 caracteres)",
            example = "Mochila com chaveiro vermelho e um caderno dentro")
    @NotBlank(message = "A descrição é obrigatória.")
    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
    String descricao,

    @Schema(description = "Cor predominante", example = "Azul")
    @NotBlank(message = "A cor é obrigatória.")
    @Size(max = 255, message = "A cor deve ter no máximo 255 caracteres.")
    String cor,

    @Schema(description = "Categoria do objeto", example = "Bolsas")
    @NotBlank(message = "A categoria é obrigatória.")
    @Size(max = 255, message = "A categoria deve ter no máximo 255 caracteres.")
    String categoria,

    @Schema(description = "PERDIDO (procuro meu objeto) ou ENCONTRADO (achei um objeto)",
            example = "PERDIDO")
    @NotNull(message = "O tipo do objeto é obrigatório.")
    TipoObjeto tipo,

    @Schema(description = "Quando o objeto foi perdido ou encontrado (não pode ser futuro)",
            example = "2026-12-01T10:00:00")
    @NotNull(message = "A data da ocorrência é obrigatória.")
    @PastOrPresent(message = "A data da ocorrência não pode estar no futuro.")
    LocalDateTime dataOcorrencia,

    @Schema(description = "Obrigatório quando o tipo é ENCONTRADO: APOIO (setor de apoio) "
            + "ou OUTRO (o objeto está com outra pessoa). Ignorado para PERDIDO.",
            example = "APOIO")
    LocalEntrega localEntrega,

    @Schema(description = "Telefone ou @ para contato (obrigatório em todo anúncio)",
            example = "(84) 99999-0000")
    @NotBlank(message = "O meio de contato é obrigatório.")
    @Size(max = 255, message = "O meio de contato deve ter no máximo 255 caracteres.")
    String contato

) {}
