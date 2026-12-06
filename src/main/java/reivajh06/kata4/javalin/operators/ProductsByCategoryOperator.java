package reivajh06.kata4.javalin.operators;

import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.domain.model.ProductCategory;
import reivajh06.kata4.http.EndpointContext;
import reivajh06.kata4.http.EndpointException;
import reivajh06.kata4.http.EndpointOperator;
import reivajh06.kata4.http.HttpStatus;
import reivajh06.kata4.schemas.responses.ProductsByCategoryResponse;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class ProductsByCategoryOperator implements EndpointOperator<Void, ProductsByCategoryResponse> {

	private final Function<ProductCategory, Map<UUID, Product>> productRetriever;

	public ProductsByCategoryOperator(Function<ProductCategory, Map<UUID, Product>> productRetriever) {
		this.productRetriever = productRetriever;
	}

	@Override
	public ProductsByCategoryResponse run(EndpointContext ctx, Void input) {
		String category = ctx.pathParams().get("category");
		ProductCategory productCategory;

		try {
			productCategory = ProductCategory.valueOf(category);

		} catch (IllegalArgumentException e) {
			throw new EndpointException(HttpStatus.NOT_FOUND, "Category %s is either not supported or is misspelled".formatted(category));
		}

		return new ProductsByCategoryResponse(productRetriever.apply(productCategory));
	}
}