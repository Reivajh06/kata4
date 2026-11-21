package reivajh06.kata4.architecture.domain;

import reivajh06.kata4.architecture.domain.exceptions.ApiException;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;
import reivajh06.kata4.architecture.ports.JsonHandler;

import java.util.Map;

public class EndpointHandler<I, O> {

	public static <I, O> EndpointHandler<I, O> of(EndpointOperator<I, O> operator, Class<I> inputType, JsonHandler jsonHandler) {
		return new EndpointHandler<>(operator, inputType, jsonHandler);
	}

	public static <I, O> EndpointHandler<I, O> of(EndpointOperator<I, O> operator, JsonHandler jsonHandler) {
		return new EndpointHandler<>(operator, jsonHandler);
	}

	private final EndpointOperator<I, O> operator;
	private final Class<I> inputType;
	private final JsonHandler jsonHandler;

	private EndpointHandler(EndpointOperator<I, O> operator, Class<I> inputType, JsonHandler jsonHandler) {
		this.operator = operator;
		this.inputType = inputType;
		this.jsonHandler = jsonHandler;
	}

	private EndpointHandler(EndpointOperator<I, O> operator, JsonHandler jsonHandler) {
		this.operator = operator;
		this.inputType = (Class<I>) Void.class;
		this.jsonHandler = jsonHandler;
	}

	public void handle(EndpointContext ctx) {
		try {
			I input = parseBody(ctx.body());
			O output = operator.run(ctx, input);

			if(output == null) return;

			ctx.setStatus(HttpStatus.OK)
					.sendResponse(jsonHandler.serialize(output));

		} catch(ApiException e) {
			ctx.setStatus(e.status())
					.sendResponse(jsonHandler.serialize(Map.of(
					"error", e.status().name(),
					"message",  e.getMessage()
			)));

		} catch(Exception e) {
			ctx.setStatus(HttpStatus.INTERNAL_SERVER_ERROR)
					.sendResponse(jsonHandler.serialize(Map.of(
							"error", HttpStatus.INTERNAL_SERVER_ERROR.name(),
							"message",  "Unexpected exception occurred while processing request"
					)));
		}
	}

	private I parseBody(String body) {
		if(inputType == Void.class) return null;

		I input;
		try {
			input = jsonHandler.deserialize(body, inputType);
		} catch(Exception e) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is not valid JSON");
		}

		if(input == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
		return input;
	}
}
