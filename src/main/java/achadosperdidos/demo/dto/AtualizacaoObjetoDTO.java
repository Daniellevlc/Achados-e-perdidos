package achadosperdidos.demo.dto;

// Importação dos enums.
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.StatusObjeto;
import achadosperdidos.demo.enums.TipoObjeto;

// Importação das validações.
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// Dados utilizados para atualizar um objeto.
// Todos os campos são opcionais: só o que for enviado é alterado.
// Quando enviado, um texto não pode ficar em branco.
// As fotos são gerenciadas em /objetos/{id}/fotos.
public record AtualizacaoObjetoDTO(

    @Pattern(regexp = "(?s).*\\S.*", message = "O nome não pode ficar em branco.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    String nome,

    @Pattern(regexp = "(?s).*\\S.*", message = "A descrição não pode ficar em branco.")
    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
    String descricao,

    @Pattern(regexp = "(?s).*\\S.*", message = "A cor não pode ficar em branco.")
    @Size(max = 255, message = "A cor deve ter no máximo 255 caracteres.")
    String cor,

    @Pattern(regexp = "(?s).*\\S.*", message = "A categoria não pode ficar em branco.")
    @Size(max = 255, message = "A categoria deve ter no máximo 255 caracteres.")
    String categoria,

    TipoObjeto tipo,

    @PastOrPresent(message = "A data da ocorrência não pode estar no futuro.")
    LocalDateTime dataOcorrencia,

    // Para marcar como DEVOLVIDO ou ENCERRADO.
    StatusObjeto status,

    LocalEntrega localEntrega,

    @Pattern(regexp = "(?s).*\\S.*", message = "O meio de contato não pode ficar em branco.")
    @Size(max = 255, message = "O meio de contato deve ter no máximo 255 caracteres.")
    String contato

) {}
