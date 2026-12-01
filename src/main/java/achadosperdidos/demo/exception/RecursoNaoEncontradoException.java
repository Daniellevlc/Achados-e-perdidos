
package achadosperdidos.demo.exception;

// Exceção para quando um registro não for encontrado.
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
