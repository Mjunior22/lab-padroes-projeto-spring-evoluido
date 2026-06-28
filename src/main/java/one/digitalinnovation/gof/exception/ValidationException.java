package one.digitalinnovation.gof.exception;

/**
 * Exceção lançada quando algum {@link one.digitalinnovation.gof.validation.ClienteValidator}
 * da Chain of Responsibility rejeita o {@link one.digitalinnovation.gof.model.Cliente}.
 *
 * @author Junior
 */
public class ValidationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ValidationException(String message) {
		super(message);
	}

}
