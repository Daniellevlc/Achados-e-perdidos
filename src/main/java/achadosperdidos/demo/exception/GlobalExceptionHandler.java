package achadosperdidos.demo.exception;

import achadosperdidos.demo.dto.ErroRespostaDTO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Objects;
import java.util.stream.Collectors;

// Centraliza o tratamento de erros da API.
// Todas as respostas seguem o formato { "status": 400, "mensagem": "..." }.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Monta a resposta de erro padrão.
    private ResponseEntity<ErroRespostaDTO> resposta(
            HttpStatus status,
            String mensagem
    ) {
        return ResponseEntity
                .status(status)
                .body(new ErroRespostaDTO(status.value(), mensagem));
    }

    // 404: objeto, usuário ou foto inexistente.
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroRespostaDTO> tratarNaoEncontrado(
            RecursoNaoEncontradoException erro) {

        return resposta(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    // 404: rota que não existe.
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroRespostaDTO> tratarRotaInexistente(
            NoResourceFoundException erro) {

        return resposta(HttpStatus.NOT_FOUND, "Rota não encontrada.");
    }

    // 400: regra de negócio violada.
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroRespostaDTO> tratarRegraNegocio(
            RegraNegocioException erro) {

        return resposta(HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    // 400: campos inválidos nos DTOs (junta todas as mensagens).
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroRespostaDTO> tratarValidacao(
            MethodArgumentNotValidException erro) {

        String mensagem = erro.getBindingResult()
                .getAllErrors()
                .stream()
                .map(e -> e.getDefaultMessage())
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(" "));

        if (mensagem.isBlank()) {
            mensagem = "Os dados enviados são inválidos.";
        }

        return resposta(HttpStatus.BAD_REQUEST, mensagem);
    }

    // 400: JSON mal formatado, data inválida ou valor de enum inexistente.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroRespostaDTO> tratarCorpoInvalido(
            HttpMessageNotReadableException erro) {

        return resposta(
                HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido. Verifique o JSON, o formato "
                + "das datas (yyyy-MM-ddTHH:mm:ss) e os valores dos campos "
                + "de opção."
        );
    }

    // 400: parâmetro obrigatório ausente na URL.
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroRespostaDTO> tratarParametroAusente(
            MissingServletRequestParameterException erro) {

        return resposta(
                HttpStatus.BAD_REQUEST,
                "O parâmetro '" + erro.getParameterName() + "' é obrigatório."
        );
    }

    // 400: arquivo não enviado no upload.
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErroRespostaDTO> tratarArquivoAusente(
            MissingServletRequestPartException erro) {

        return resposta(
                HttpStatus.BAD_REQUEST,
                "Envie o arquivo no campo '" + erro.getRequestPartName() + "'."
        );
    }

    // 400: parâmetro com tipo errado (por exemplo, id não numérico).
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroRespostaDTO> tratarTipoInvalido(
            MethodArgumentTypeMismatchException erro) {

        return resposta(
                HttpStatus.BAD_REQUEST,
                "Valor inválido para o parâmetro '" + erro.getName() + "'."
        );
    }

    // 401: falha de autenticação, como senha incorreta.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErroRespostaDTO> tratarAutenticacao(
            AuthenticationException erro) {

        return resposta(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos.");
    }

    // 403: usuário sem permissão para a ação.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroRespostaDTO> tratarAcessoNegado(
            AccessDeniedException erro) {

        return resposta(
                HttpStatus.FORBIDDEN,
                "Você não tem autorização para realizar esta ação."
        );
    }

    // 405: método HTTP não permitido para a rota.
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroRespostaDTO> tratarMetodoInvalido(
            HttpRequestMethodNotSupportedException erro) {

        return resposta(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Método HTTP não permitido para esta rota."
        );
    }

    // 409: violação de restrição do banco (por exemplo, e-mail duplicado).
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroRespostaDTO> tratarConflito(
            DataIntegrityViolationException erro) {

        return resposta(
                HttpStatus.CONFLICT,
                "Já existe um registro com esses dados."
        );
    }

    // 413: foto maior que o limite configurado.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErroRespostaDTO> tratarArquivoGrande(
            MaxUploadSizeExceededException erro) {

        return resposta(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "A foto excede o tamanho máximo de 5 MB."
        );
    }

    // 415: tipo de conteúdo não suportado pela rota.
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroRespostaDTO> tratarTipoConteudo(
            HttpMediaTypeNotSupportedException erro) {

        return resposta(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Tipo de conteúdo não suportado para esta rota."
        );
    }

    // 500: qualquer erro inesperado (registrado no log para facilitar o debug).
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroRespostaDTO> tratarErroGeral(Exception erro) {

        log.error("Erro inesperado na API", erro);

        return resposta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno na API."
        );
    }
}
