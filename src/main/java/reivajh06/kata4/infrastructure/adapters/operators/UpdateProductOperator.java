package reivajh06.kata4.infrastructure.adapters.operators;

import reivajh06.kata4.architecture.domain.HttpStatus;
import reivajh06.kata4.architecture.domain.dtos.UpdateProductRequest;
import reivajh06.kata4.architecture.domain.exceptions.ApiException;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;

import java.util.function.BiPredicate;

public class UpdateProductOperator implements EndpointOperator<UpdateProductRequest, Void> {

	private final BiPredicate<Product, Integer> productUpdater;

	public UpdateProductOperator(BiPredicate<Product, Integer> productUpdater) {
		this.productUpdater = productUpdater;
	}

	@Override
	public Void run(EndpointContext ctx, UpdateProductRequest request) {
		Product product = request.product();
		int stock = request.stock();

		if(stock < 0) throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot update product's stocks with a stock quantity less than zero");
		if(!productUpdater.test(product, stock)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Failed to update product %s with stock quantity of %s".formatted(product.name(), stock));
		}

		return null;
	}
}
