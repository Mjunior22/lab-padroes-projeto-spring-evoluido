package one.digitalinnovation.gof.exception;

/**
 * Exceção lançada quando um {@link one.digitalinnovation.gof.model.Cliente}
 * não é encontrado pelo ID informado.
 *
 * @author Junior
 */
public class ClienteNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ClienteNotFoundException(Long id) {
		super("Cliente não encontrado para o ID: " + id);
	}

}
