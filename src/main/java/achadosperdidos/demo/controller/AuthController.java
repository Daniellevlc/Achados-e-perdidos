
package achadosperdidos.demo.controller;

// Importação dos DTOs de autenticação.
import achadosperdidos.demo.dto.CadastroUsuarioDTO;
import achadosperdidos.demo.dto.LoginDTO;
import achadosperdidos.demo.dto.TokenDTO;

// Importação do serviço de autenticação.
import achadosperdidos.demo.service.AuthService;

// Importações do Spring.
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Controla as operações de cadastro e login.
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
    @PostMapping("/cadastro")
    public ResponseEntity<TokenDTO> cadastrar(
            @RequestBody @Valid CadastroUsuarioDTO dados
    ) {

        // Realiza o cadastro e retorna HTTP 201 (Created).
        return ResponseEntity.status(201).body(authService.cadastrar(dados));
    }

    // Recebe os dados para realizar o login.
    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login(
            @RequestBody @Valid LoginDTO dados
    ) {

        // Realiza o login e retorna o token JWT.
        return ResponseEntity.ok(authService.login(dados));
    }
}

