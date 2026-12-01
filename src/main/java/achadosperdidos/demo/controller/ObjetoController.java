package achadosperdidos.demo.controller;

// Importação dos DTOs utilizados pelo controller.
import achadosperdidos.demo.dto.AtualizacaoObjetoDTO;
import achadosperdidos.demo.dto.CadastroObjetoDTO;
import achadosperdidos.demo.dto.ObjetoRespostaDTO;

// Importação do serviço responsável pelas regras de negócio.
import achadosperdidos.demo.service.ObjetoService;

// Importações do Spring.
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// Controla as requisições relacionadas aos objetos e às suas fotos.
@RestController
@RequestMapping("/objetos")
public class ObjetoController {

    private final ObjetoService objetoService;

    public ObjetoController(ObjetoService objetoService) {
        this.objetoService = objetoService;
    }

    // Cadastra um novo objeto (HTTP 201).
    @PostMapping
    public ResponseEntity<ObjetoRespostaDTO> cadastrar(
            @RequestBody @Valid CadastroObjetoDTO dados,
            Authentication autenticacao
    ) {
        return ResponseEntity
                .status(201)
                .body(objetoService.cadastrar(dados, autenticacao.getName()));
    }

    // Lista os anúncios pendentes.
    @GetMapping
    public ResponseEntity<List<ObjetoRespostaDTO>> listarTodos() {
        return ResponseEntity.ok(objetoService.listarTodos());
    }

    // Lista os anúncios do usuário logado, em qualquer status.
    @GetMapping("/meus")
    public ResponseEntity<List<ObjetoRespostaDTO>> listarMeus(
            Authentication autenticacao
    ) {
        return ResponseEntity.ok(objetoService.listarMeus(autenticacao.getName()));
    }

    // Pesquisa anúncios pendentes pelo nome, cor ou categoria.
    @GetMapping("/pesquisar")
    public ResponseEntity<List<ObjetoRespostaDTO>> pesquisar(
            @RequestParam String termo
    ) {
        return ResponseEntity.ok(objetoService.pesquisar(termo));
    }

    // Busca um objeto pelo identificador.
    @GetMapping("/{id}")
    public ResponseEntity<ObjetoRespostaDTO> buscarPorId(
            @PathVariable Long id,
            Authentication autenticacao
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
    @PutMapping("/{id}")
    public ResponseEntity<ObjetoRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid AtualizacaoObjetoDTO dados,
            Authentication autenticacao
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
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id,
            Authentication autenticacao
    ) {
        objetoService.excluir(id, autenticacao.getName(), isAdmin(autenticacao));

        return ResponseEntity.noContent().build();
    }

    // Envia uma foto para o anúncio (campo "arquivo" do multipart/form-data).
    @PostMapping(
            value = "/{id}/fotos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ObjetoRespostaDTO> adicionarFoto(
            @PathVariable Long id,
            @RequestParam("arquivo") MultipartFile arquivo,
            Authentication autenticacao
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
    @DeleteMapping("/{id}/fotos/{nomeArquivo}")
    public ResponseEntity<ObjetoRespostaDTO> removerFoto(
            @PathVariable Long id,
            @PathVariable String nomeArquivo,
            Authentication autenticacao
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
