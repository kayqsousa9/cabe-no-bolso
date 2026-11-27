package cabenobolso.model;

/** Exceção verificada para entradas inválidas ou violação de regras de negócio. */
public class ValidacaoException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
