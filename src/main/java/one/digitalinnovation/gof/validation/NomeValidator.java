package one.digitalinnovation.gof.validation;

import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.exception.ValidationException;
import one.digitalinnovation.gof.model.Cliente;

/**
 * Elo da Chain of Responsibility responsável por validar o nome do
 * {@link Cliente}.
 *
 * @author Junior
 */
@Component
public class NomeValidator extends ClienteValidator {

	@Override
	protected void validarRegra(Cliente cliente) {
		if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
			throw new ValidationException("O nome do cliente é obrigatório.");
		}
		if (cliente.getNome().trim().length() < 3) {
			throw new ValidationException("O nome do cliente deve ter ao menos 3 caracteres.");
		}
	}

}
