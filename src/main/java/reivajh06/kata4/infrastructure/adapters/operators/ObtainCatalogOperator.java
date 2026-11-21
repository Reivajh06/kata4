package reivajh06.kata4.infrastructure.adapters.operators;

import reivajh06.kata4.architecture.domain.dtos.ObtainCatalogResponse;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.EndpointOperator;

import java.util.List;
import java.util.function.Function;

public class ObtainCatalogOperator implements EndpointOperator<Void, ObtainCatalogResponse> {

	private final Function<Boolean, List<Product>> productSupplier;

	public ObtainCatalogOperator(Function<Boolean, List<Product>> productSupplier) {
		this.productSupplier = productSupplier;
	}

	@Override
	public ObtainCatalogResponse run(EndpointContext ctx, Void input) {
		boolean allProducts = ctx.queryParams().getOrDefault("all", List.of()).contains("true");

		return new ObtainCatalogResponse(productSupplier.apply(allProducts));
	}
}
