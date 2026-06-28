package one.digitalinnovation.gof.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Centraliza o tratamento de exceções da API REST, traduzindo-as em
 * respostas HTTP coerentes em vez de stacktraces genéricos (HTTP 500).
 *
 * @author Junior
 */
@RestControllerAdvice
public class RestExceptionHandler {

	@ExceptionHandler(ClienteNotFoundException.class)
	public ResponseEntity<ErroResposta> handleClienteNotFound(ClienteNotFoundException ex) {
		ErroResposta erro = new ErroResposta(HttpStatus.NOT_FOUND.value(), ex.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
	}

	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<ErroResposta> handleValidation(ValidationException ex) {
		ErroResposta erro = new ErroResposta(HttpStatus.BAD_REQUEST.value(), ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
	}

	/**
	 * Corpo padronizado de erro retornado pela API.
	 */
	public static class ErroResposta {

		private final Instant timestamp = Instant.now();
		private final int status;
		private final String mensagem;

		public ErroResposta(int status, String mensagem) {
			this.status = status;
			this.mensagem = mensagem;
		}

		public Instant getTimestamp() {
			return timestamp;
		}

		public int getStatus() {
			return status;
		}

		public String getMensagem() {
			return mensagem;
		}

	}

}
