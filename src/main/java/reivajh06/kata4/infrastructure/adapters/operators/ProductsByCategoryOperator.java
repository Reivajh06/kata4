package reivajh06.kata4.infrastructure.adapters.operators;

import reivajh06.kata4.architecture.domain.HttpStatus;
import reivajh06.kata4.architecture.domain.dtos.ProductsByCategoryResponse;
import reivajh06.kata4.architecture.domain.exceptions.ApiException;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.domain.model.ProductCategory;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;

import java.util.List;
import java.util.function.Function;

public class ProductsByCategoryOperator implements EndpointOperator<Void, ProductsByCategoryResponse> {

	private final Function<ProductCategory, List<Product>> productRetriever;

	public ProductsByCategoryOperator(Function<ProductCategory, List<Product>> productRetriever) {
		this.productRetriever = productRetriever;
	}

	@Override
	public ProductsByCategoryResponse run(EndpointContext ctx, Void input) {
		String category = ctx.pathParams().get("category");
		ProductCategory productCategory;

		try {
			productCategory = ProductCategory.valueOf(category);

		} catch (IllegalArgumentException e) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Category %s is either not supported or is misspelled".formatted(category));
		}

		return new ProductsByCategoryResponse(productRetriever.apply(productCategory));
	}
}
