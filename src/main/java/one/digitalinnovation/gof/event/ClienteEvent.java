package one.digitalinnovation.gof.event;

import org.springframework.context.ApplicationEvent;

import one.digitalinnovation.gof.model.Cliente;

/**
 * Evento do padrão <b>Observer</b>, publicado pelo
 * {@link one.digitalinnovation.gof.service.impl.ClienteServiceImpl} (Subject)
 * sempre que um {@link Cliente} é inserido, atualizado ou removido.
 * <p>
 * O Spring atua como infraestrutura do Observer: o publisher
 * ({@link org.springframework.context.ApplicationEventPublisher}) notifica
 * automaticamente todos os {@code @EventListener} registrados, sem que o
 * Subject precise conhecer seus Observers.
 *
 * @author Junior
 */
public class ClienteEvent extends ApplicationEvent {

	private static final long serialVersionUID = 1L;

	public enum Tipo {
		INSERIDO, ATUALIZADO, DELETADO
	}

	private final Long clienteId;
	private final Tipo tipo;

	public ClienteEvent(Object source, Long clienteId, Tipo tipo) {
		super(source);
		this.clienteId = clienteId;
		this.tipo = tipo;
	}

	public Long getClienteId() {
		return clienteId;
	}

	public Tipo getTipo() {
		return tipo;
	}

}
