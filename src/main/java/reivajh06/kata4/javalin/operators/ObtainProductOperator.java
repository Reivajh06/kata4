package reivajh06.kata4.javalin.operators;

import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.http.EndpointContext;
import reivajh06.kata4.http.EndpointException;
import reivajh06.kata4.http.EndpointOperator;
import reivajh06.kata4.http.HttpStatus;
import reivajh06.kata4.schemas.responses.ObtainProductResponse;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public class ObtainProductOperator implements EndpointOperator<Void, ObtainProductResponse> {

	private final Function<UUID, Optional<Product>> productSupplier;

	public ObtainProductOperator(Function<UUID, Optional<Product>> productSupplier) {
		this.productSupplier = productSupplier;
	}

	@Override
	public ObtainProductResponse run(EndpointContext ctx, Void input) {
		UUID id = UUID.fromString(ctx.pathParams().get("product_id"));

		Optional<Product> product = productSupplier.apply(id);

		if(product.isEmpty()) {
			throw new EndpointException(HttpStatus.NOT_FOUND, "This product is not sold. Make sure to write the product name, brand an category correctly");
		}

		return new ObtainProductResponse(product.get());
	}

	private void validatePathParam(String param, String paramName) {
		if(param == null) throw new EndpointException(HttpStatus.BAD_REQUEST, "Product %s is required".formatted(paramName));
	}
}