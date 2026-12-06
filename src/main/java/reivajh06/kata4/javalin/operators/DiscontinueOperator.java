package reivajh06.kata4.javalin.operators;

import reivajh06.kata4.http.EndpointContext;
import reivajh06.kata4.http.EndpointException;
import reivajh06.kata4.http.EndpointOperator;
import reivajh06.kata4.http.HttpStatus;

import java.util.UUID;
import java.util.function.Predicate;

public class DiscontinueOperator implements EndpointOperator<Void, Void> {

	private final Predicate<UUID> discontinueOperation;

	public DiscontinueOperator(Predicate<UUID> discontinueOperation) {
		this.discontinueOperation = discontinueOperation;
	}

	@Override
	public Void run(EndpointContext ctx, Void input) {
		UUID id = ctx.uuidPathParam("product_id");

		if(!discontinueOperation.test(id)) {
			throw new EndpointException(HttpStatus.NOT_FOUND, "Product of id %s is already discontinued or has never been sold".formatted(id));
		}

		return null;
	}
}
