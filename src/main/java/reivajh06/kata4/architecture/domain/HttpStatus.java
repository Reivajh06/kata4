package reivajh06.kata4.architecture.domain;

public enum HttpStatus {

	NOT_FOUND(404),
	FORBIDDEN(403),
	OK(200);

	private final int code;

	HttpStatus(int code) {
		this.code = code;
	}
}
