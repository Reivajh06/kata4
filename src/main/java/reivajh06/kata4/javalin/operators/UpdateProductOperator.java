package reivajh06.kata4.javalin.operators;

import reivajh06.kata4.http.EndpointContext;
import reivajh06.kata4.http.EndpointException;
import reivajh06.kata4.http.EndpointOperator;
import reivajh06.kata4.http.HttpStatus;

import java.util.UUID;
import java.util.function.BiPredicate;

public class UpdateProductOperator implements EndpointOperator<Void, Void> {

	private final BiPredicate<UUID, Integer> productUpdater;

	public UpdateProductOperator(BiPredicate<UUID, Integer> productUpdater) {
		this.productUpdater = productUpdater;
	}

	@Override
	public Void run(EndpointContext ctx, Void request) {
		UUID productId = ctx.uuidPathParam("product_id");
		int stocks;

		try {
			stocks = Integer.parseInt(ctx.pathParams().get("stocks"));

		} catch (NumberFormatException e) {
			throw new EndpointException(HttpStatus.BAD_REQUEST, "Specified stocks %s does not have a valid format".formatted(ctx.pathParams().get("stocks")));
		}

		if(stocks < 0) throw new EndpointException(HttpStatus.BAD_REQUEST, "Cannot update product's stocks with a stock quantity less than zero");
		if(!productUpdater.test(productId, stocks)) {
			throw new EndpointException(HttpStatus.NOT_FOUND, "Failed to update product with id %s with stock quantity of %s as the product has not been found".formatted(productId, stocks));
		}

		return null;
	}
}