package one.digitalinnovation.gof.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer concreto: reage aos {@link ClienteEvent} publicados, registrando
 * um log de auditoria. Poderia facilmente ser estendido para enviar um
 * e-mail, publicar em uma fila (Kafka/RabbitMQ) ou gravar em uma tabela de
 * auditoria, sem qualquer alteração no Subject ({@code ClienteServiceImpl}).
 *
 * @author Junior
 */
@Component
public class ClienteAuditListener {

	private static final Logger logger = LoggerFactory.getLogger(ClienteAuditListener.class);

	@EventListener
	public void aoReceberEvento(ClienteEvent event) {
		logger.info("[AUDITORIA] Cliente ID {} -> {}", event.getClienteId(), event.getTipo());
	}

}
