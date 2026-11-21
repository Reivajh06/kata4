package reivajh06.kata4.infrastructure.adapters.operators;

import reivajh06.kata4.architecture.domain.dtos.UpdateCatalogRequest;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;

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
