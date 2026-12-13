package achadosperdidos.demo.dto;

// Importação dos enums.
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.StatusObjeto;
import achadosperdidos.demo.enums.TipoObjeto;

import io.swagger.v3.oas.annotations.media.Schema;

// Importação para trabalhar com datas e horários.
import java.time.LocalDateTime;
import java.util.List;

// Informações apresentadas ao consultar um objeto.
public record ObjetoRespostaDTO(

    @Schema(description = "Identificador do anúncio", example = "1")
    Long id,

    @Schema(description = "Nome do objeto", example = "Mochila azul")
    String nome,

    @Schema(description = "Descrição do objeto")
    String descricao,

    @Schema(description = "Cor predominante", example = "Azul")
    String cor,

    @Schema(description = "Categoria", example = "Bolsas")
    String categoria,

    @Schema(description = "PERDIDO ou ENCONTRADO", example = "PERDIDO")
    TipoObjeto tipo,

    @Schema(description = "PENDENTE (em aberto), DEVOLVIDO ou ENCERRADO", example = "PENDENTE")
    StatusObjeto status,

    @Schema(description = "Quando o objeto foi perdido ou encontrado")
    LocalDateTime dataOcorrencia,

    @Schema(description = "Quando o anúncio foi publicado (automático)")
    LocalDateTime dataPublicacao,

    @Schema(description = "Onde o objeto foi deixado (somente ENCONTRADO): APOIO ou OUTRO", example = "APOIO")
    LocalEntrega localEntrega,

    // Telefone ou @ para falar com quem publicou o anúncio.
    @Schema(description = "Telefone ou @ para falar com quem publicou o anúncio",
            example = "(84) 99999-0000")
    String contato,

    // Caminhos das fotos, por exemplo "/fotos/uuid.jpg".
    @Schema(description = "Caminhos das fotos (até 5). Abra em GET /fotos/{nome}",
            example = "[\"/fotos/3f2b8c1e-5d4a-4e6b-9a7c-1b2d3e4f5a6b.jpg\"]")
    List<String> fotos,

    @Schema(description = "Identificador do usuário que publicou o anúncio", example = "1")
    Long usuarioId,

    @Schema(description = "Nome do usuário que publicou o anúncio", example = "Maria Silva")
    String nomeUsuario

) {}
