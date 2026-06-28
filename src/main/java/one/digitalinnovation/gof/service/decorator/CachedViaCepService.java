package one.digitalinnovation.gof.service.decorator;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.service.ViaCepFeignClient;
import one.digitalinnovation.gof.service.ViaCepService;

/**
 * Padrão <b>Decorator</b>: envolve o {@link ViaCepFeignClient} (client Feign
 * "puro") adicionando uma camada de cache em memória, sem alterar o client
 * gerado pelo Feign.
 * <p>
 * É a única implementação de {@link ViaCepService} no contexto Spring, e o
 * client Feign é de um tipo próprio ({@link ViaCepFeignClient}) - portanto
 * não há ambiguidade de beans nem necessidade de {@code @Primary},
 * {@code @Qualifier} ou {@code contextId}.
 *
 * @author Junior
 */
@Service
public class CachedViaCepService implements ViaCepService {

	private static final Logger logger = LoggerFactory.getLogger(CachedViaCepService.class);

	private final ViaCepFeignClient viaCepFeignClient;
	private final Map<String, Endereco> cache = new ConcurrentHashMap<>();

	public CachedViaCepService(ViaCepFeignClient viaCepFeignClient) {
		this.viaCepFeignClient = viaCepFeignClient;
	}

	@Override
	public Endereco consultarCep(String cep) {
		return cache.computeIfAbsent(cep, key -> {
			logger.info("Cache MISS para o CEP {} - consultando ViaCEP...", key);
			return viaCepFeignClient.consultarCep(key);
		});
	}

}
