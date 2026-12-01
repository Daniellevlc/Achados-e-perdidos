package achadosperdidos.demo.service;

import achadosperdidos.demo.exception.RecursoNaoEncontradoException;
import achadosperdidos.demo.exception.RegraNegocioException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

// Guarda, lê e apaga as fotos dos objetos na pasta de uploads.
@Service
public class FotoService {

    private static final Logger log = LoggerFactory.getLogger(FotoService.class);

    // Os arquivos são salvos como "<uuid>.<extensão>".
    // Esse padrão também impede acessar arquivos fora da pasta de uploads.
    private static final Pattern NOME_VALIDO = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
            + "\\.(jpg|png|webp)$"
    );

    private final Path pasta;

    // Cria a pasta de uploads caso ela ainda não exista.
    public FotoService(@Value("${app.upload.dir}") String diretorio) {

        this.pasta = Path.of(diretorio).toAbsolutePath().normalize();

        try {
            Files.createDirectories(pasta);
        } catch (IOException erro) {
            throw new IllegalStateException(
                    "Não foi possível criar a pasta de uploads: " + pasta, erro
            );
        }
    }

    // Valida a imagem, salva com um nome único e devolve o nome do arquivo.
    public String salvar(MultipartFile arquivo) {

        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("Envie um arquivo de imagem.");
        }

        byte[] conteudo;

        try {
            conteudo = arquivo.getBytes();
        } catch (IOException erro) {
            throw new UncheckedIOException("Falha ao ler a foto enviada.", erro);
        }

        // O formato é identificado pelo conteúdo do arquivo,
        // pois o nome e o tipo informados pelo cliente podem ser falsos.
        String extensao = detectarExtensao(conteudo);

        if (extensao == null) {
            throw new RegraNegocioException(
                    "Formato de imagem inválido. Envie JPG, PNG ou WEBP."
            );
        }

        String nome = UUID.randomUUID() + "." + extensao;

        try {
            Files.write(pasta.resolve(nome), conteudo);
        } catch (IOException erro) {
            throw new UncheckedIOException("Falha ao salvar a foto.", erro);
        }

        return nome;
    }

    // Carrega uma foto para ser exibida.
    public Resource carregar(String nome) {

        if (nome == null || !NOME_VALIDO.matcher(nome).matches()) {
            throw new RecursoNaoEncontradoException("Foto não encontrada.");
        }

        Path arquivo = pasta.resolve(nome);

        if (!Files.isReadable(arquivo)) {
            throw new RecursoNaoEncontradoException("Foto não encontrada.");
        }

        return new FileSystemResource(arquivo);
    }

    // Apaga uma foto do disco. Falhas são apenas registradas no log.
    public void excluir(String nome) {

        if (nome == null || !NOME_VALIDO.matcher(nome).matches()) {
            return;
        }

        try {
            Files.deleteIfExists(pasta.resolve(nome));
        } catch (IOException erro) {
            log.warn("Não foi possível apagar a foto {}", nome, erro);
        }
    }

    // Informa o tipo de mídia a partir da extensão do arquivo.
    public static MediaType tipoMidia(String nome) {

        if (nome.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }

        if (nome.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }

        return MediaType.IMAGE_JPEG;
    }

    // Identifica JPG, PNG ou WEBP pelos primeiros bytes do arquivo.
    private String detectarExtensao(byte[] b) {

        // JPG: FF D8 FF
        if (b.length > 3
                && (b[0] & 0xFF) == 0xFF
                && (b[1] & 0xFF) == 0xD8
                && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }

        // PNG: 89 'P' 'N' 'G'
        if (b.length > 4
                && (b[0] & 0xFF) == 0x89
                && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "png";
        }

        // WEBP: "RIFF" + 4 bytes de tamanho + "WEBP"
        if (b.length > 12
                && "RIFF".equals(new String(b, 0, 4, StandardCharsets.US_ASCII))
                && "WEBP".equals(new String(b, 8, 4, StandardCharsets.US_ASCII))) {
            return "webp";
        }

        return null;
    }
}
