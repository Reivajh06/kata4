package reivajh06.kata4.infrastructure.adapters.operators;

import reivajh06.kata4.architecture.domain.HttpStatus;
import reivajh06.kata4.architecture.domain.Inventory;
import reivajh06.kata4.architecture.domain.dtos.ObtainProductStocksResponse;
import reivajh06.kata4.architecture.domain.exceptions.ApiException;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.domain.model.ProductCategory;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;

import java.util.function.Function;

public class ObtainProductStocksOperator implements EndpointOperator<Void, ObtainProductStocksResponse> {

	private final Function<Product, Integer> productStocksSupplier;

	public ObtainProductStocksOperator(Function<Product, Integer> productStocksSupplier) {
		this.productStocksSupplier = productStocksSupplier;
	}

	@Override
	public ObtainProductStocksResponse run(EndpointContext ctx, Void input) {
		String name = ctx.pathParams().get("name");
		String brand = ctx.pathParams().get("brand");
		String category = ctx.pathParams().get("category");

		validatePathParam(name, "name");
		validatePathParam(brand, "brand");
		validatePathParam(category, "category");

		ProductCategory productCategory;

		try {
			productCategory = ProductCategory.valueOf(category.toUpperCase());

		} catch(IllegalArgumentException e) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Product category not found for specified category: %s".formatted(category));
		}

		Product product = new Product(name, productCategory, brand);
		int stocks = productStocksSupplier.apply(product);

		if(stocks == Inventory.NOT_SOLD) {
			throw new ApiException(HttpStatus.NOT_FOUND, "This product is not sold. Make sure to write the product name, brand an category correctly");
		}

		return new ObtainProductStocksResponse(product, stocks);
	}

	private void validatePathParam(String param, String paramName) {
		if(param == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Product %s is required".formatted(paramName));
	}

	@Override
	public Void deserializeBody(String body) {
		return null;
	}
}
