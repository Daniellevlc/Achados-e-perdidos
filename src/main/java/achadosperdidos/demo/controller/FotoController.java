package achadosperdidos.demo.controller;

import achadosperdidos.demo.dto.ErroRespostaDTO;
import achadosperdidos.demo.service.FotoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Exibe as fotos dos objetos.
// A rota é pública para que as tags <img> do front-end funcionem
// (elas não conseguem enviar o token no cabeçalho).
@Tag(name = "Fotos")
@RestController
@RequestMapping("/fotos")
public class FotoController {

    private final FotoService fotoService;

    public FotoController(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    @Operation(
            summary = "Exibir foto",
            description = "Devolve a imagem (JPG, PNG ou WEBP). Rota pública, para funcionar em tags img "
                + "do site. O nome do arquivo vem no campo fotos do anúncio."
    )
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imagem",
                    content = @Content(mediaType = "image/*", schema = @Schema(type = "string", format = "binary"))),
            @ApiResponse(responseCode = "404", description = "Foto não encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErroRespostaDTO.class),
                            examples = @ExampleObject(name = "Exemplo", value = "{\"status\": 404, \"mensagem\": \"Foto não encontrada.\"}")))
    })
    @GetMapping("/{nome}")
    public ResponseEntity<Resource> buscar(
            @Parameter(description = "Nome do arquivo da foto", example = "3f2b8c1e-5d4a-4e6b-9a7c-1b2d3e4f5a6b.jpg")
            @PathVariable String nome
    ) {

        Resource foto = fotoService.carregar(nome);

        return ResponseEntity.ok()
                .contentType(FotoService.tipoMidia(nome))
                .body(foto);
    }
}
