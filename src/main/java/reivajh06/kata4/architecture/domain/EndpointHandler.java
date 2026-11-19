package reivajh06.kata4.architecture.domain;

import reivajh06.kata4.architecture.domain.exceptions.ApiException;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;
import reivajh06.kata4.architecture.ports.JsonHandler;

import java.util.Map;

public class EndpointHandler<I, O> {

	public static <I, O> EndpointHandler<I, O> of(EndpointOperator<I, O> operator, JsonHandler jsonHandler) {
		return new EndpointHandler<>(operator, jsonHandler);
	}

	private final EndpointOperator<I, O> operator;
	private final JsonHandler jsonHandler;

	private EndpointHandler(EndpointOperator<I, O> operator, JsonHandler jsonHandler) {
		this.operator = operator;
		this.jsonHandler = jsonHandler;
	}

	public void handle(EndpointContext ctx) {
		try {
			I input = operator.deserializeBody(ctx.body());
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
			ctx.setStatus(HttpStatus.BAD_REQUEST)
					.sendResponse(jsonHandler.serialize(Map.of(
							"error", HttpStatus.BAD_REQUEST.name(),
							"message",  "Unexpected exception occurred while processing request"
					)));
		}
	}
}
