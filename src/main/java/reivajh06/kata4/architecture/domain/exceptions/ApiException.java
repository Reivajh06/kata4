package reivajh06.kata4.architecture.domain.exceptions;

import reivajh06.kata4.architecture.domain.HttpStatus;

public class ApiException extends RuntimeException {

	private final HttpStatus status;

	public ApiException(HttpStatus status, String message, Exception cause) {
		super(message, cause);

		this.status = status;
	}

	public HttpStatus status() {
		return status;
	}
}
