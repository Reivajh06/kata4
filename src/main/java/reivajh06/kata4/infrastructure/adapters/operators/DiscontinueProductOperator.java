package reivajh06.kata4.infrastructure.adapters.operators;

import reivajh06.kata4.architecture.domain.HttpStatus;
import reivajh06.kata4.architecture.domain.exceptions.ApiException;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.domain.model.ProductCategory;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;

import java.util.function.Predicate;

public class DiscontinueProductOperator implements EndpointOperator<Void, Void> {

	private final Predicate<Product> discontinueOperation;

	public DiscontinueProductOperator(Predicate<Product> discontinueOperation) {
		this.discontinueOperation = discontinueOperation;
	}

	@Override
	public Void run(EndpointContext ctx, Void input) {
		String name = ctx.pathParams().get("name");
		String brand = ctx.pathParams().get("brand");
		String category = ctx.pathParams().get("category");

		validatePathParam(name, "name");
		validatePathParam(brand, "brand");
		validatePathParam(category, "category");

		ProductCategory productCategory;

		try {
			productCategory = ProductCategory.valueOf(category.toUpperCase());

		} catch (IllegalArgumentException e) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Product category not found for specified category: %s".formatted(category));
		}

		Product product = new Product(name, productCategory, brand);

		if(!discontinueOperation.test(product)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "This product is already discontinued or has never been sold");
		}

		return null;
	}

	private void validatePathParam(String param, String paramName) {
		if(param == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Product %s is required".formatted(paramName));
	}
}
