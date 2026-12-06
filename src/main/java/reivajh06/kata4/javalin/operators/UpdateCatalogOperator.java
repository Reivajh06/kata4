package reivajh06.kata4.javalin.operators;

import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.http.EndpointContext;
import reivajh06.kata4.http.EndpointOperator;
import reivajh06.kata4.schemas.requests.UpdateCatalogRequest;

import java.util.List;
import java.util.function.Consumer;

public class UpdateCatalogOperator implements EndpointOperator<UpdateCatalogRequest, Void> {

	private final Consumer<List<Product>> catalogUpdater;

	public UpdateCatalogOperator(Consumer<List<Product>> catalogUpdater) {
		this.catalogUpdater = catalogUpdater;
	}

	@Override
	public Void run(EndpointContext ctx, UpdateCatalogRequest input) {
		catalogUpdater.accept(input.products());
		return null;
	}
}