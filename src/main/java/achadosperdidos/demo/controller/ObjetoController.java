package achadosperdidos.demo.controller;

// Importação dos DTOs utilizados pelo controller.
import achadosperdidos.demo.dto.AtualizacaoObjetoDTO;
import achadosperdidos.demo.dto.CadastroObjetoDTO;
import achadosperdidos.demo.dto.ErroRespostaDTO;
import achadosperdidos.demo.dto.ObjetoRespostaDTO;

// Importação do serviço responsável pelas regras de negócio.
import achadosperdidos.demo.service.ObjetoService;

// Importações do Swagger e do Spring.
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// Controla as requisições relacionadas aos objetos e às suas fotos.
@Tag(name = "Objetos")
@RestController
@RequestMapping("/objetos")
public class ObjetoController {

    private final ObjetoService objetoService;

    public ObjetoController(ObjetoService objetoService) {
        this.objetoService = objetoService;
    }

    // Cadastra um novo objeto (HTTP 201).
    @Operation(
            summary = "Cadastrar objeto",
            description = "Publica um anúncio de objeto perdido ou encontrado. O anúncio nasce com status "
                + "PENDENTE e fica ligado ao usuário logado. Para ENCONTRADO, informe "
                + "localEntrega (APOIO ou OUTRO); para PERDIDO, o local é ignorado. O meio de "
                + "contato é obrigatório. As fotos são enviadas depois, em POST "
                + "/objetos/{id}/fotos."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(mediaType = "application/json", examples = {
                    @ExampleObject(name = "Objeto perdido", value = """
                            {
                              "nome": "Mochila azul",
                              "descricao": "Mochila com chaveiro vermelho",
                              "cor": "Azul",
                              "categoria": "Bolsas",
                              "tipo": "PERDIDO",
                              "dataOcorrencia": "2026-12-01T10:00:00",
                              "contato": "(84) 99999-0000"
                            }"""),
                    @ExampleObject(name = "Objeto encontrado", value = """
                            {
                              "nome": "Chave de casa",
                              "descricao": "Chave com chaveiro de ursinho",
                              "cor": "Prata",
                              "categoria": "Chaves",
                              "tipo": "ENCONTRADO",
                              "dataOcorrencia": "2026-12-01T10:00:00",
                              "localEntrega": "APOIO",
                              "contato": "@maria.silva"
                            }""")
            })
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Anúncio criado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ObjetoRespostaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (campo obrigatório, data futura, ENCONTRADO sem local...)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = {
                                    @ExampleObject(name = "Campo obrigatório", value = "{\"status\": 400, \"mensagem\": \"A cor é obrigatória.\"}"),
                                    @ExampleObject(name = "Encontrado sem local", value = "{\"status\": 400, \"mensagem\": \"Informe onde o objeto foi deixado.\"}"),
                                    @ExampleObject(name = "Data futura", value = "{\"status\": 400, \"mensagem\": \"A data da ocorrência não pode estar no futuro.\"}")})),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}")))
    })
    @PostMapping
    public ResponseEntity<ObjetoRespostaDTO> cadastrar(
            @RequestBody @Valid CadastroObjetoDTO dados,
            @Parameter(hidden = true) Authentication autenticacao
    ) {
        return ResponseEntity
                .status(201)
                .body(objetoService.cadastrar(dados, autenticacao.getName()));
    }

    // Lista os anúncios pendentes.
    @Operation(
            summary = "Listar anúncios pendentes",
            description = "Lista os anúncios em aberto (PENDENTE), perdidos e encontrados, do mais "
                + "recente para o mais antigo. Anúncios devolvidos ou encerrados não aparecem "
                + "aqui."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de anúncios pendentes",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ObjetoRespostaDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}")))
    })
    @GetMapping
    public ResponseEntity<List<ObjetoRespostaDTO>> listarTodos() {
        return ResponseEntity.ok(objetoService.listarTodos());
    }

    // Lista os anúncios do usuário logado, em qualquer status.
    @Operation(
            summary = "Listar meus anúncios",
            description = "Lista todos os anúncios do usuário logado, em qualquer situação (PENDENTE, "
                + "DEVOLVIDO ou ENCERRADO)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista dos anúncios do usuário",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ObjetoRespostaDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}")))
    })
    @GetMapping("/meus")
    public ResponseEntity<List<ObjetoRespostaDTO>> listarMeus(
            @Parameter(hidden = true) Authentication autenticacao
    ) {
        return ResponseEntity.ok(objetoService.listarMeus(autenticacao.getName()));
    }

    // Pesquisa anúncios pendentes pelo nome, cor ou categoria.
    @Operation(
            summary = "Pesquisar anúncios",
            description = "Pesquisa entre os anúncios pendentes pelo nome, cor ou categoria, sem "
                + "diferenciar maiúsculas de minúsculas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Anúncios encontrados (lista vazia se nada combinar)",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ObjetoRespostaDTO.class)))),
            @ApiResponse(responseCode = "400", description = "Parâmetro termo ausente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 400, \"mensagem\": \"O parâmetro 'termo' é obrigatório.\"}"))),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}")))
    })
    @GetMapping("/pesquisar")
    public ResponseEntity<List<ObjetoRespostaDTO>> pesquisar(
            @Parameter(description = "Texto a procurar no nome, cor ou categoria", example = "mochila")
            @RequestParam String termo
    ) {
        return ResponseEntity.ok(objetoService.pesquisar(termo));
    }

    // Busca um objeto pelo identificador.
    @Operation(
            summary = "Buscar anúncio por ID",
            description = "Busca um anúncio. Anúncios que não estão pendentes (devolvidos ou encerrados) "
                + "só podem ser vistos pelo dono ou por um administrador; para os demais, a "
                + "resposta é 404."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Anúncio encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ObjetoRespostaDTO.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}"))),
            @ApiResponse(responseCode = "404", description = "Anúncio não encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 404, \"mensagem\": \"Objeto não encontrado.\"}")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ObjetoRespostaDTO> buscarPorId(
            @Parameter(description = "Identificador do anúncio", example = "1") @PathVariable Long id,
            @Parameter(hidden = true) Authentication autenticacao
    ) {
        return ResponseEntity.ok(
                objetoService.buscarPorId(
                        id,
                        autenticacao.getName(),
                        isAdmin(autenticacao)
                )
        );
    }

    // Atualiza as informações de um objeto, inclusive o status.
    // Só o dono do anúncio ou um administrador pode fazer isso.
    @Operation(
            summary = "Atualizar anúncio ou alterar a situação",
            description = "Atualização parcial: só os campos enviados são alterados. Para marcar como "
                + "devolvido, envie status DEVOLVIDO (ou ENCERRADO). Só o dono ou um "
                + "administrador pode alterar. Depois de DEVOLVIDO ou ENCERRADO o anúncio fica "
                + "travado e não aceita mais alterações."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Envie apenas os campos que deseja alterar.",
            content = @Content(mediaType = "application/json", examples = {
                    @ExampleObject(name = "Marcar como devolvido", value = "{\"status\": \"DEVOLVIDO\"}"),
                    @ExampleObject(name = "Alterar contato", value = "{\"contato\": \"@maria.silva\"}")
            })
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Anúncio atualizado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ObjetoRespostaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou anúncio já devolvido/encerrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = {
                                    @ExampleObject(name = "Anúncio finalizado", value = "{\"status\": 400, \"mensagem\": \"Anúncios devolvidos ou encerrados não podem mais ser alterados.\"}"),
                                    @ExampleObject(name = "Texto em branco", value = "{\"status\": 400, \"mensagem\": \"O nome não pode ficar em branco.\"}")})),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}"))),
            @ApiResponse(responseCode = "403", description = "Sem permissão: só o dono do anúncio ou um administrador",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 403, \"mensagem\": \"Você não tem autorização para realizar esta ação.\"}"))),
            @ApiResponse(responseCode = "404", description = "Anúncio não encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 404, \"mensagem\": \"Objeto não encontrado.\"}")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<ObjetoRespostaDTO> atualizar(
            @Parameter(description = "Identificador do anúncio", example = "1") @PathVariable Long id,
            @RequestBody @Valid AtualizacaoObjetoDTO dados,
            @Parameter(hidden = true) Authentication autenticacao
    ) {
        return ResponseEntity.ok(
                objetoService.atualizar(
                        id,
                        dados,
                        autenticacao.getName(),
                        isAdmin(autenticacao)
                )
        );
    }

    // Exclui um anúncio (HTTP 204).
    @Operation(
            summary = "Excluir anúncio",
            description = "Exclui o anúncio e apaga as fotos dele. Só o dono ou um administrador pode "
                + "excluir (inclusive anúncios já devolvidos ou encerrados)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Anúncio excluído"),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}"))),
            @ApiResponse(responseCode = "403", description = "Sem permissão: só o dono do anúncio ou um administrador",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 403, \"mensagem\": \"Você não tem autorização para realizar esta ação.\"}"))),
            @ApiResponse(responseCode = "404", description = "Anúncio não encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 404, \"mensagem\": \"Objeto não encontrado.\"}")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Identificador do anúncio", example = "1") @PathVariable Long id,
            @Parameter(hidden = true) Authentication autenticacao
    ) {
        objetoService.excluir(id, autenticacao.getName(), isAdmin(autenticacao));

        return ResponseEntity.noContent().build();
    }

    // Envia uma foto para o anúncio (campo "arquivo" do multipart/form-data).
    @Operation(
            summary = "Enviar foto do anúncio",
            description = "Anexa uma foto ao anúncio. Envie o arquivo no campo arquivo (multipart/form- "
                + "data). Aceita JPG, PNG ou WEBP de até 5 MB, no máximo 5 fotos por anúncio. O "
                + "formato é verificado pelo conteúdo do arquivo. Só o dono ou um administrador "
                + "pode enviar, e apenas enquanto o anúncio está PENDENTE."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Foto salva; devolve o anúncio atualizado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ObjetoRespostaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Arquivo ausente, formato inválido, limite de 5 fotos ou anúncio finalizado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = {
                                    @ExampleObject(name = "Formato inválido", value = "{\"status\": 400, \"mensagem\": \"Formato de imagem inválido. Envie JPG, PNG ou WEBP.\"}"),
                                    @ExampleObject(name = "Limite de fotos", value = "{\"status\": 400, \"mensagem\": \"Cada anúncio pode ter no máximo 5 fotos.\"}"),
                                    @ExampleObject(name = "Anúncio finalizado", value = "{\"status\": 400, \"mensagem\": \"Anúncios devolvidos ou encerrados não podem mais ser alterados.\"}")})),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}"))),
            @ApiResponse(responseCode = "403", description = "Sem permissão: só o dono do anúncio ou um administrador",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 403, \"mensagem\": \"Você não tem autorização para realizar esta ação.\"}"))),
            @ApiResponse(responseCode = "404", description = "Anúncio não encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 404, \"mensagem\": \"Objeto não encontrado.\"}"))),
            @ApiResponse(responseCode = "413", description = "Foto maior que 5 MB",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 413, \"mensagem\": \"A foto excede o tamanho máximo de 5 MB.\"}")))
    })
    @PostMapping(
            value = "/{id}/fotos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ObjetoRespostaDTO> adicionarFoto(
            @Parameter(description = "Identificador do anúncio", example = "1") @PathVariable Long id,
            @Parameter(description = "Imagem JPG, PNG ou WEBP (até 5 MB)")
            @RequestParam("arquivo") MultipartFile arquivo,
            @Parameter(hidden = true) Authentication autenticacao
    ) {
        return ResponseEntity
                .status(201)
                .body(objetoService.adicionarFoto(
                        id,
                        arquivo,
                        autenticacao.getName(),
                        isAdmin(autenticacao)
                ));
    }

    // Remove uma foto do anúncio pelo nome do arquivo.
    @Operation(
            summary = "Remover foto do anúncio",
            description = "Remove uma foto do anúncio e apaga o arquivo. Use o nome do arquivo que "
                + "aparece no campo fotos do anúncio (a parte depois de /fotos/)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Foto removida; devolve o anúncio atualizado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ObjetoRespostaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Anúncio já devolvido ou encerrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 400, \"mensagem\": \"Anúncios devolvidos ou encerrados não podem mais ser alterados.\"}"))),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}"))),
            @ApiResponse(responseCode = "403", description = "Sem permissão: só o dono do anúncio ou um administrador",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 403, \"mensagem\": \"Você não tem autorização para realizar esta ação.\"}"))),
            @ApiResponse(responseCode = "404", description = "Anúncio ou foto não encontrados",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = {
                                    @ExampleObject(name = "Anúncio inexistente", value = "{\"status\": 404, \"mensagem\": \"Objeto não encontrado.\"}"),
                                    @ExampleObject(name = "Foto inexistente", value = "{\"status\": 404, \"mensagem\": \"Foto não encontrada neste anúncio.\"}")}))
    })
    @DeleteMapping("/{id}/fotos/{nomeArquivo}")
    public ResponseEntity<ObjetoRespostaDTO> removerFoto(
            @Parameter(description = "Identificador do anúncio", example = "1") @PathVariable Long id,
            @Parameter(description = "Nome do arquivo da foto", example = "3f2b8c1e-5d4a-4e6b-9a7c-1b2d3e4f5a6b.jpg")
            @PathVariable String nomeArquivo,
            @Parameter(hidden = true) Authentication autenticacao
    ) {
        return ResponseEntity.ok(
                objetoService.removerFoto(
                        id,
                        nomeArquivo,
                        autenticacao.getName(),
                        isAdmin(autenticacao)
                )
        );
    }

    // Verifica se o usuário autenticado é administrador.
    private boolean isAdmin(Authentication autenticacao) {
        return autenticacao.getAuthorities().stream()
                .anyMatch(autoridade ->
                        autoridade.getAuthority().equals("ROLE_ADMIN")
                );
    }
}
