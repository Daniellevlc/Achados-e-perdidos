package achadosperdidos.demo.controller;

import achadosperdidos.demo.dto.ErroRespostaDTO;
import achadosperdidos.demo.dto.UsuarioRespostaDTO;
import achadosperdidos.demo.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Usuários")
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Dados do usuário logado (qualquer usuário autenticado).
    @Operation(
            summary = "Consultar meus dados",
            description = "Devolve os dados do usuário dono do token, incluindo o perfil (USER ou ADMIN)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dados do usuário logado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioRespostaDTO.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}")))
    })
    @GetMapping("/me")
    public ResponseEntity<UsuarioRespostaDTO> meusDados(
            @Parameter(hidden = true) Authentication autenticacao
    ) {
        return ResponseEntity.ok(
                usuarioService.buscarPorEmail(autenticacao.getName())
        );
    }

    // Lista todos os usuários (restrito ao administrador).
    @Operation(
            summary = "Listar usuários (administrador)",
            description = "Lista todos os usuários cadastrados. Restrito ao perfil ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuários",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = UsuarioRespostaDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}"))),
            @ApiResponse(responseCode = "403", description = "Acesso restrito ao administrador",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 403, \"mensagem\": \"Você não tem autorização para realizar esta ação.\"}")))
    })
    @GetMapping
    public ResponseEntity<List<UsuarioRespostaDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    // Busca um usuário pelo ID (restrito ao administrador).
    @Operation(
            summary = "Buscar usuário por ID (administrador)",
            description = "Busca um usuário pelo identificador. Restrito ao perfil ADMIN."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioRespostaDTO.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado: token ausente, inválido ou expirado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"Autenticação necessária. Faça login novamente.\"}"))),
            @ApiResponse(responseCode = "403", description = "Acesso restrito ao administrador",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 403, \"mensagem\": \"Você não tem autorização para realizar esta ação.\"}"))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 404, \"mensagem\": \"Usuário não encontrado.\"}")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespostaDTO> buscarPorId(
            @Parameter(description = "Identificador do usuário", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }
}
