package one.digitalinnovation.gof.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import one.digitalinnovation.gof.event.ClienteEvent;
import one.digitalinnovation.gof.exception.ClienteNotFoundException;
import one.digitalinnovation.gof.exception.ValidationException;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.ClienteRepository;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.model.EnderecoRepository;
import one.digitalinnovation.gof.service.impl.ClienteServiceImpl;
import one.digitalinnovation.gof.validation.CepValidator;
import one.digitalinnovation.gof.validation.NomeValidator;

/**
 * Testes unitários da Strategy {@link ClienteServiceImpl}, cobrindo a Chain
 * of Responsibility de validação, o disparo de eventos (Observer) e o
 * tratamento de "não encontrado".
 *
 * @author Junior
 */
@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

	@Mock
	private ClienteRepository clienteRepository;
	@Mock
	private EnderecoRepository enderecoRepository;
	@Mock
	private ViaCepService viaCepService;
	@Mock
	private ApplicationEventPublisher eventPublisher;

	@InjectMocks
	private ClienteServiceImpl clienteService;

	private final NomeValidator nomeValidator = new NomeValidator();
	private final CepValidator cepValidator = new CepValidator();

	@BeforeEach
	void setUp() throws Exception {
		// Injeta os validadores reais (não há necessidade de mocká-los).
		setField("nomeValidator", nomeValidator);
		setField("cepValidator", cepValidator);
	}

	private void setField(String field, Object value) throws Exception {
		var f = ClienteServiceImpl.class.getDeclaredField(field);
		f.setAccessible(true);
		f.set(clienteService, value);
	}

	private Cliente clienteValido() {
		Cliente cliente = new Cliente();
		cliente.setNome("João da Silva");
		Endereco endereco = new Endereco();
		endereco.setCep("01001000");
		cliente.setEndereco(endereco);
		return cliente;
	}

	@Test
	void deveInserirClienteValidoEPublicarEvento() {
		Cliente cliente = clienteValido();
		when(enderecoRepository.findById("01001000")).thenReturn(Optional.empty());
		when(viaCepService.consultarCep("01001000")).thenReturn(cliente.getEndereco());

		clienteService.inserir(cliente);

		verify(clienteRepository, times(1)).save(cliente);
		verify(eventPublisher, times(1)).publishEvent(any(ClienteEvent.class));
	}

	@Test
	void deveRejeitarClienteComNomeInvalido() {
		Cliente cliente = clienteValido();
		cliente.setNome("Jo");

		assertThrows(ValidationException.class, () -> clienteService.inserir(cliente));
		verify(clienteRepository, never()).save(any());
		verify(eventPublisher, never()).publishEvent(any());
	}

	@Test
	void deveRejeitarClienteComCepInvalido() {
		Cliente cliente = clienteValido();
		cliente.getEndereco().setCep("123");

		assertThrows(ValidationException.class, () -> clienteService.inserir(cliente));
		verify(clienteRepository, never()).save(any());
	}

	@Test
	void deveLancarExcecaoAoBuscarClienteInexistente() {
		when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

		ClienteNotFoundException ex = assertThrows(ClienteNotFoundException.class,
				() -> clienteService.buscarPorId(99L));
		assertEquals("Cliente não encontrado para o ID: 99", ex.getMessage());
	}

	@Test
	void deveReutilizarEnderecoExistentePeloCepSemChamarViaCep() {
		Cliente cliente = clienteValido();
		when(enderecoRepository.findById("01001000")).thenReturn(Optional.of(cliente.getEndereco()));

		clienteService.inserir(cliente);

		verify(viaCepService, never()).consultarCep(any());
		verify(clienteRepository, times(1)).save(cliente);
	}

}
