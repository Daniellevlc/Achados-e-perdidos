package achadosperdidos.demo.dto;

// Importação dos enums.
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.StatusObjeto;
import achadosperdidos.demo.enums.TipoObjeto;

// Importação para trabalhar com datas e horários.
import java.time.LocalDateTime;
import java.util.List;

// Informações apresentadas ao consultar um objeto.
public record ObjetoRespostaDTO(

    Long id,
    String nome,
    String descricao,
    String cor,
    String categoria,
    TipoObjeto tipo,
    StatusObjeto status,
    LocalDateTime dataOcorrencia,
    LocalDateTime dataPublicacao,
    LocalEntrega localEntrega,
    // Telefone ou @ para falar com quem publicou o anúncio.
    String contato,

    // Caminhos das fotos, por exemplo "/fotos/uuid.jpg".
    List<String> fotos,

    // Identificador e nome do usuário responsável pelo anúncio.
    Long usuarioId,
    String nomeUsuario

) {}
