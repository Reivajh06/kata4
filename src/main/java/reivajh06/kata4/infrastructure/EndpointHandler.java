package reivajh06.kata4.infrastructure;

import java.util.Map;
import java.util.logging.Logger;

public class EndpointHandler<I, O> {

	public static <I, O> EndpointHandler<I, O> of(EndpointOperator<I, O> operator, Class<I> inputType) {
		return new EndpointHandler<>(operator, inputType);
	}

	public static <I, O> EndpointHandler<I, O> of(EndpointOperator<I, O> operator) {
		return new EndpointHandler<>(operator);
	}

	private final EndpointOperator<I, O> operator;
	private final Logger logger;
	private final Class<I> inputType;

	private EndpointHandler(EndpointOperator<I, O> operator, Class<I> inputType) {
		this.operator = operator;
		this.inputType = inputType;
		logger = Logger.getLogger(getClass().getName());
	}

	private EndpointHandler(EndpointOperator<I, O> operator) {
		this(operator, (Class<I>) Void.class);
	}

	public void handle(EndpointContext ctx) {
		try {
			I input = parseBody(ctx.body());
			O output = operator.run(ctx, input);

			if(output == null) return;

			ctx.setStatus(HttpStatus.OK)
					.sendResponse(JsonHandler.serialize(output));

			logger.info("Request processed for operator %s ended successfully with status code %s sending DTO %s\n".formatted(
					operator.getClass().getName(),
					HttpStatus.OK,
					output.getClass().getName()
			));

		} catch(ApiException e) {
			ctx.setStatus(e.status())
					.sendResponse(JsonHandler.serialize(Map.of(
					"error", e.status().name(),
					"message",  e.getMessage()
			)));

			logger.warning("Request processed for operator %s failed with status code %s. Error message: %s\n".formatted(
					operator.getClass().getName(),
					e.status(),
					e.getMessage()
			));

		} catch(Exception e) {
			ctx.setStatus(HttpStatus.INTERNAL_SERVER_ERROR)
					.sendResponse(JsonHandler.serialize(Map.of(
							"error", HttpStatus.INTERNAL_SERVER_ERROR.name(),
							"message",  "Unexpected exception occurred while processing request"
					)));

			logger.severe("Request processed for operator %s failed by an internal error %s. Error message: %s\n".formatted(
					operator.getClass().getName(),
					HttpStatus.INTERNAL_SERVER_ERROR,
					e.getMessage()
			));
		}
	}

	private I parseBody(String body) {
		if(inputType == Void.class) return null;

		I input;
		try {
			input = JsonHandler.deserialize(body, inputType);
		} catch(Exception e) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is not valid JSON");
		}

		if(input == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
		return input;
	}
}
