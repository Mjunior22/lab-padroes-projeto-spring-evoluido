package one.digitalinnovation.gof.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import one.digitalinnovation.gof.event.ClienteEvent;
import one.digitalinnovation.gof.exception.ClienteNotFoundException;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.ClienteRepository;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.model.EnderecoRepository;
import one.digitalinnovation.gof.service.ClienteService;
import one.digitalinnovation.gof.service.ViaCepService;
import one.digitalinnovation.gof.validation.CepValidator;
import one.digitalinnovation.gof.validation.ClienteValidator;
import one.digitalinnovation.gof.validation.NomeValidator;

/**
 * Implementação da <b>Strategy</b> {@link ClienteService}, a qual pode ser
 * injetada pelo Spring (via {@link Autowired}). Com isso, como essa classe é um
 * {@link Service}, ela será tratada como um <b>Singleton</b>.
 *
 * Também atua como <b>Subject</b> do padrão <b>Observer</b>, publicando
 * {@link ClienteEvent} a cada operação de escrita, e dispara a
 * <b>Chain of Responsibility</b> de validação antes de persistir um Cliente.
 *
 * @author falvojr
 * @author Junior
 */
@Service
public class ClienteServiceImpl implements ClienteService {

	// Singleton: Injetar os componentes do Spring com @Autowired.
	@Autowired
	private ClienteRepository clienteRepository;
	@Autowired
	private EnderecoRepository enderecoRepository;
	@Autowired
	private ViaCepService viaCepService;
	@Autowired
	private ApplicationEventPublisher eventPublisher;

	// Chain of Responsibility: validadores encadeados, injetados pelo Spring.
	@Autowired
	private NomeValidator nomeValidator;
	@Autowired
	private CepValidator cepValidator;

	// Strategy: Implementar os métodos definidos na interface.
	// Facade: Abstrair integrações com subsistemas, provendo uma interface simples.

	@Override
	public Iterable<Cliente> buscarTodos() {
		// Buscar todos os Clientes.
		return clienteRepository.findAll();
	}

	@Override
	public Cliente buscarPorId(Long id) {
		// Buscar Cliente por ID.
		return clienteRepository.findById(id)
				.orElseThrow(() -> new ClienteNotFoundException(id));
	}

	@Override
	public void inserir(Cliente cliente) {
		validar(cliente);
		salvarClienteComCep(cliente);
		eventPublisher.publishEvent(new ClienteEvent(this, cliente.getId(), ClienteEvent.Tipo.INSERIDO));
	}

	@Override
	public void atualizar(Long id, Cliente cliente) {
		// Buscar Cliente por ID, caso exista:
		Optional<Cliente> clienteBd = clienteRepository.findById(id);
		if (clienteBd.isEmpty()) {
			throw new ClienteNotFoundException(id);
		}
		validar(cliente);
		cliente.setId(id);
		salvarClienteComCep(cliente);
		eventPublisher.publishEvent(new ClienteEvent(this, id, ClienteEvent.Tipo.ATUALIZADO));
	}

	@Override
	public void deletar(Long id) {
		if (!clienteRepository.existsById(id)) {
			throw new ClienteNotFoundException(id);
		}
		// Deletar Cliente por ID.
		clienteRepository.deleteById(id);
		eventPublisher.publishEvent(new ClienteEvent(this, id, ClienteEvent.Tipo.DELETADO));
	}

	/**
	 * Monta e executa a Chain of Responsibility de validação do Cliente.
	 */
	private void validar(Cliente cliente) {
		ClienteValidator chain = nomeValidator;
		chain.proximo(cepValidator);
		chain.validar(cliente);
	}

	private void salvarClienteComCep(Cliente cliente) {
		// Verificar se o Endereco do Cliente já existe (pelo CEP).
		String cep = cliente.getEndereco().getCep();
		Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
			// Caso não exista, integrar com o ViaCEP (via Decorator com cache)
			// e persistir o retorno.
			Endereco novoEndereco = viaCepService.consultarCep(cep);
			enderecoRepository.save(novoEndereco);
			return novoEndereco;
		});
		cliente.setEndereco(endereco);
		// Inserir Cliente, vinculando o Endereco (novo ou existente).
		clienteRepository.save(cliente);
	}

}
