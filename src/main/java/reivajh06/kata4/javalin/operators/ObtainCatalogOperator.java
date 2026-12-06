package reivajh06.kata4.javalin.operators;

import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.http.EndpointContext;
import reivajh06.kata4.http.EndpointOperator;
import reivajh06.kata4.schemas.responses.ObtainCatalogResponse;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class ObtainCatalogOperator implements EndpointOperator<Void, ObtainCatalogResponse> {

	private final Function<Boolean, Map<UUID, Product>> productSupplier;

	public ObtainCatalogOperator(Function<Boolean, Map<UUID, Product>> productSupplier) {
		this.productSupplier = productSupplier;
	}

	@Override
	public ObtainCatalogResponse run(EndpointContext ctx, Void input) {
		boolean allProducts = ctx.queryParams().getOrDefault("all", List.of()).contains("true");

		return new ObtainCatalogResponse(productSupplier.apply(allProducts));
	}
}