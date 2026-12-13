package achadosperdidos.demo.controller;

// Importação dos DTOs de autenticação.
import achadosperdidos.demo.dto.CadastroUsuarioDTO;
import achadosperdidos.demo.dto.ErroRespostaDTO;
import achadosperdidos.demo.dto.LoginDTO;
import achadosperdidos.demo.dto.TokenDTO;

// Importação do serviço de autenticação.
import achadosperdidos.demo.service.AuthService;

// Importações do Swagger e do Spring.
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Controla as operações de cadastro e login.
@Tag(name = "Autenticação")
@RestController
@RequestMapping("/auth")
public class AuthController {

    // Serviço responsável pela autenticação.
    private final AuthService authService;

    // Injeta o serviço pelo construtor.
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Recebe os dados para cadastrar um usuário.
    @Operation(
            summary = "Cadastrar usuário",
            description = "Cria uma conta com perfil USER e já devolve um token JWT, então o usuário sai "
                + "logado. O e-mail deve ser único (é guardado em minúsculas) e a senha é salva "
                + "com criptografia BCrypt."
    )
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário criado, com o token na resposta",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TokenDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já cadastrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = {
                                    @ExampleObject(name = "Senha curta", value = "{\"status\": 400, \"mensagem\": \"A senha deve ter entre 8 e 72 caracteres.\"}"),
                                    @ExampleObject(name = "E-mail duplicado", value = "{\"status\": 400, \"mensagem\": \"Este e-mail já está cadastrado.\"}")}))
    })
    @PostMapping("/cadastro")
    public ResponseEntity<TokenDTO> cadastrar(
            @RequestBody @Valid CadastroUsuarioDTO dados
    ) {

        // Realiza o cadastro e retorna HTTP 201 (Created).
        return ResponseEntity.status(201).body(authService.cadastrar(dados));
    }

    // Recebe os dados para realizar o login.
    @Operation(
            summary = "Fazer login",
            description = "Valida o e-mail e a senha e devolve um token JWT válido por 2 horas. Copie o "
                + "campo token e cole no botão Authorize (somente o token, sem a palavra Bearer)."
    )
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado, com o token na resposta",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TokenDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = {
                                    @ExampleObject(name = "E-mail inválido", value = "{\"status\": 400, \"mensagem\": \"Informe um e-mail válido.\"}"),
                                    @ExampleObject(name = "Senha ausente", value = "{\"status\": 400, \"mensagem\": \"A senha é obrigatória.\"}")})),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha incorretos",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 401, \"mensagem\": \"E-mail ou senha incorretos.\"}")))
    })
    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login(
            @RequestBody @Valid LoginDTO dados
    ) {

        // Realiza o login e retorna o token JWT.
        return ResponseEntity.ok(authService.login(dados));
    }
}
