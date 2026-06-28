package one.digitalinnovation.gof.validation;

import one.digitalinnovation.gof.model.Cliente;

/**
 * Define o padrão <b>Chain of Responsibility</b> aplicado à validação de
 * {@link Cliente}. Cada implementação concreta valida uma regra específica
 * e, se aprovada, repassa a validação para o próximo elo da corrente
 * (encadeado via {@link #proximo(ClienteValidator)}).
 *
 * @author Junior
 */
public abstract class ClienteValidator {

	private ClienteValidator proximo;

	/**
	 * Encadeia o próximo validador, retornando-o para permitir chamadas fluentes
	 * (ex: {@code v1.proximo(v2).proximo(v3)}).
	 */
	public ClienteValidator proximo(ClienteValidator proximo) {
		this.proximo = proximo;
		return proximo;
	}

	/**
	 * Executa a validação própria e, se aprovada, repassa para o próximo elo.
	 */
	public final void validar(Cliente cliente) {
		validarRegra(cliente);
		if (proximo != null) {
			proximo.validar(cliente);
		}
	}

	/**
	 * Regra de validação específica de cada implementação concreta.
	 */
	protected abstract void validarRegra(Cliente cliente);

}
