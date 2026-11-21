package reivajh06.kata4.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.staticfiles.Location;
import reivajh06.kata4.architecture.domain.EndpointHandler;
import reivajh06.kata4.architecture.domain.Inventory;
import reivajh06.kata4.architecture.domain.dtos.UpdateProductRequest;
import reivajh06.kata4.architecture.ports.JsonHandler;
import reivajh06.kata4.infrastructure.adapters.JavalinEndpointContext;
import reivajh06.kata4.infrastructure.adapters.operators.*;
import reivajh06.kata4.architecture.domain.dtos.UpdateCatalogRequest;

public class WarehouseServer {

	 private final int port;
	 private final Javalin server;
	 private final Inventory inventory;
	 private final JsonHandler jsonHandler;

	public WarehouseServer(int port, JsonHandler jsonHandler) {
		this.port = port;
		server = Javalin.create(this::configureEndpoints);
		inventory = new Inventory();
		this.jsonHandler = jsonHandler;
	}

	private void configureEndpoints(JavalinConfig config) {
		config.staticFiles.add("/web", Location.CLASSPATH);

		config.routes.get(
				"/warehouse/catalog",
				c -> EndpointHandler.of(new ObtainCatalogOperator(inventory::catalog), jsonHandler).handle(JavalinEndpointContext.of(c))
		);
		config.routes.get(
				"/warehouse/catalog/{category}",
				c -> EndpointHandler.of(new ProductsByCategoryOperator(inventory::productsByCategory), jsonHandler).handle(JavalinEndpointContext.of(c))
		);
		config.routes.get(
				"/warehouse/stocks/{name}/{brand}/{category}",
				c -> EndpointHandler.of(new ObtainProductStocksOperator(inventory::stocksOf), jsonHandler).handle(JavalinEndpointContext.of(c))
		);
		config.routes.put(
				"/warehouse/catalog/update",
				c -> EndpointHandler.of(new UpdateCatalogOperator(inventory::setCatalog), UpdateCatalogRequest.class, jsonHandler).handle(JavalinEndpointContext.of(c))
		);
		config.routes.put(
				"/warehouse/products/update",
				c -> EndpointHandler.of(new UpdateProductOperator(inventory::modifyStocksOf), UpdateProductRequest.class, jsonHandler).handle(JavalinEndpointContext.of(c))
				);

		config.routes.delete(
				"/warehouse/products/delete/{name}/{brand}/{category}",
				c -> EndpointHandler.of(new DiscontinueProductOperator(inventory::discontinue), jsonHandler).handle(JavalinEndpointContext.of(c))
				);
	}

	public void start() {
		server.start(port);
	}
}
