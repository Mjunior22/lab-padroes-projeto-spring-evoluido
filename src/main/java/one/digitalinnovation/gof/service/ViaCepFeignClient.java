package one.digitalinnovation.gof.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import one.digitalinnovation.gof.model.Endereco;

/**
 * Client HTTP, criado via <b>OpenFeign</b>, para o consumo da API do
 * <b>ViaCEP</b>.
 * <p>
 * Essa interface é um tipo próprio e distinto de {@link ViaCepService} de
 * propósito: assim existe exatamente UM bean Spring para cada tipo (este
 * client "puro" do Feign, e o {@code ViaCepService} implementado pelo
 * Decorator), eliminando qualquer ambiguidade na injeção de dependência -
 * sem precisar de {@code @Primary}, {@code @Qualifier} ou {@code contextId}.
 *
 * @see <a href="https://spring.io/projects/spring-cloud-openfeign">Spring Cloud OpenFeign</a>
 * @see <a href="https://viacep.com.br">ViaCEP</a>
 *
 * @author falvojr
 * @author Junior
 */
@FeignClient(name = "viacep", url = "https://viacep.com.br/ws")
public interface ViaCepFeignClient {

	@GetMapping("/{cep}/json/")
	Endereco consultarCep(@PathVariable("cep") String cep);
}
