package one.digitalinnovation.gof.service;

import one.digitalinnovation.gof.model.Endereco;

/**
 * Interface pública de consulta de CEP, usada por {@link
 * one.digitalinnovation.gof.service.impl.ClienteServiceImpl}. A única
 * implementação é o Decorator {@code CachedViaCepService}, que adiciona
 * cache em memória por cima do client Feign real ({@link ViaCepFeignClient}).
 *
 * @author Junior
 */
public interface ViaCepService {

	Endereco consultarCep(String cep);

}
