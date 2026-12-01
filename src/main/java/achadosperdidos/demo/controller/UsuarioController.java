package achadosperdidos.demo.controller;

import achadosperdidos.demo.dto.UsuarioRespostaDTO;
import achadosperdidos.demo.service.UsuarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Dados do usuário logado (qualquer usuário autenticado).
    @GetMapping("/me")
    public ResponseEntity<UsuarioRespostaDTO> meusDados(
            Authentication autenticacao
    ) {
        return ResponseEntity.ok(
                usuarioService.buscarPorEmail(autenticacao.getName())
        );
    }

    // Lista todos os usuários (restrito ao administrador).
    @GetMapping
    public ResponseEntity<List<UsuarioRespostaDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    // Busca um usuário pelo ID (restrito ao administrador).
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }
}
