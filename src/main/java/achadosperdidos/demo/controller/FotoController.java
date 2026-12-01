package achadosperdidos.demo.controller;

import achadosperdidos.demo.service.FotoService;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Exibe as fotos dos objetos.
// A rota é pública para que as tags <img> do front-end funcionem
// (elas não conseguem enviar o token no cabeçalho).
@RestController
@RequestMapping("/fotos")
public class FotoController {

    private final FotoService fotoService;

    public FotoController(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    @GetMapping("/{nome}")
    public ResponseEntity<Resource> buscar(@PathVariable String nome) {

        Resource foto = fotoService.carregar(nome);

        return ResponseEntity.ok()
                .contentType(FotoService.tipoMidia(nome))
                .body(foto);
    }
}
