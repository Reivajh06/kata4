package reivajh06.kata4.infrastructure.adapters.operators;

import reivajh06.kata4.architecture.domain.dtos.ObtainCatalogResponse;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;

import java.util.List;
import java.util.function.Supplier;

public class ObtainCatalogOperator implements EndpointOperator<Void, ObtainCatalogResponse> {

	private final Supplier<List<Product>> productSupplier;

	public ObtainCatalogOperator(Supplier<List<Product>> productSupplier) {
		this.productSupplier = productSupplier;
	}

	@Override
	public ObtainCatalogResponse run(EndpointContext ctx, Void input) {
		return new ObtainCatalogResponse(productSupplier.get());
	}

	@Override
	public Void deserializeBody(String body) {
		return null;
	}
}
