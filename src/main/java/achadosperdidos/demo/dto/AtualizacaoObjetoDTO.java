package achadosperdidos.demo.dto;

// Importação dos enums.
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.StatusObjeto;
import achadosperdidos.demo.enums.TipoObjeto;

// Importação das validações e da documentação.
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// Dados utilizados para atualizar um objeto.
// Todos os campos são opcionais: só o que for enviado é alterado.
// Quando enviado, um texto não pode ficar em branco.
// As fotos são gerenciadas em /objetos/{id}/fotos.
public record AtualizacaoObjetoDTO(

    @Schema(description = "Novo nome (opcional)", example = "Mochila verde")
    @Pattern(regexp = "(?s).*\\S.*", message = "O nome não pode ficar em branco.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    String nome,

    @Schema(description = "Nova descrição (opcional)")
    @Pattern(regexp = "(?s).*\\S.*", message = "A descrição não pode ficar em branco.")
    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
    String descricao,

    @Schema(description = "Nova cor (opcional)")
    @Pattern(regexp = "(?s).*\\S.*", message = "A cor não pode ficar em branco.")
    @Size(max = 255, message = "A cor deve ter no máximo 255 caracteres.")
    String cor,

    @Schema(description = "Nova categoria (opcional)")
    @Pattern(regexp = "(?s).*\\S.*", message = "A categoria não pode ficar em branco.")
    @Size(max = 255, message = "A categoria deve ter no máximo 255 caracteres.")
    String categoria,

    @Schema(description = "Novo tipo: PERDIDO ou ENCONTRADO (opcional)")
    TipoObjeto tipo,

    @Schema(description = "Nova data da ocorrência (opcional, não pode ser futura)")
    @PastOrPresent(message = "A data da ocorrência não pode estar no futuro.")
    LocalDateTime dataOcorrencia,

    @Schema(description = "Nova situação: DEVOLVIDO ou ENCERRADO. Depois disso o anúncio não pode mais ser alterado.",
            example = "DEVOLVIDO")
    StatusObjeto status,

    @Schema(description = "Novo local de entrega: APOIO ou OUTRO (somente para ENCONTRADO)")
    LocalEntrega localEntrega,

    @Schema(description = "Novo meio de contato (opcional)", example = "@maria.silva")
    @Pattern(regexp = "(?s).*\\S.*", message = "O meio de contato não pode ficar em branco.")
    @Size(max = 255, message = "O meio de contato deve ter no máximo 255 caracteres.")
    String contato

) {}
