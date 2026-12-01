package achadosperdidos.demo.exception;

// Exceção para quando uma regra de negócio é violada (resulta em HTTP 400).
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
