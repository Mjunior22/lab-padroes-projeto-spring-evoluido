package one.digitalinnovation.gof.validation;

import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.exception.ValidationException;
import one.digitalinnovation.gof.model.Cliente;

/**
 * Elo da Chain of Responsibility responsável por validar o formato do CEP
 * informado no endereço do {@link Cliente}, antes de consultarmos o ViaCEP.
 *
 * @author Junior
 */
@Component
public class CepValidator extends ClienteValidator {

	private static final String CEP_REGEX = "^\\d{8}$";

	@Override
	protected void validarRegra(Cliente cliente) {
		if (cliente.getEndereco() == null || cliente.getEndereco().getCep() == null) {
			throw new ValidationException("O CEP do endereço é obrigatório.");
		}

		String cep = cliente.getEndereco().getCep().replaceAll("[^0-9]", "");
		if (!cep.matches(CEP_REGEX)) {
			throw new ValidationException("CEP inválido. Informe 8 dígitos numéricos (ex: 01001000).");
		}
		// Normaliza o CEP sem máscara, garantindo consistência na chave usada
		// pelo cache do Decorator e pela busca no banco.
		cliente.getEndereco().setCep(cep);
	}

}
