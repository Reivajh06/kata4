package reivajh06.kata4.javalin;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.staticfiles.Location;
import reivajh06.kata4.domain.Inventory;
import reivajh06.kata4.http.EndpointHandler;
import reivajh06.kata4.javalin.operators.DiscontinueOperator;
import reivajh06.kata4.javalin.operators.ObtainCatalogOperator;
import reivajh06.kata4.javalin.operators.ObtainProductOperator;
import reivajh06.kata4.javalin.operators.ProductsByCategoryOperator;
import reivajh06.kata4.javalin.operators.UpdateCatalogOperator;
import reivajh06.kata4.javalin.operators.UpdateProductOperator;
import reivajh06.kata4.schemas.requests.UpdateCatalogRequest;

public class WarehouseServer {

	private final int port;
	private final Javalin server;
	private final Inventory inventory;

	public WarehouseServer(int port) {
		this.port = port;
		server = Javalin.create(this::configureEndpoints);
		inventory = new Inventory();
	}

	private void configureEndpoints(JavalinConfig config) {
		config.staticFiles.add("/web", Location.CLASSPATH);

		config.routes.get(
				"/warehouse/catalog",
				c -> EndpointHandler.of(new ObtainCatalogOperator(inventory::catalog)).handle(JavalinEndpointContext.of(c))
		);
		config.routes.get(
				"/warehouse/catalog/{category}",
				c -> EndpointHandler.of(new ProductsByCategoryOperator(inventory::productsByCategory)).handle(JavalinEndpointContext.of(c))
		);
		config.routes.get(
				"/warehouse/products/{product_id}",
				c -> EndpointHandler.of(new ObtainProductOperator(inventory::getProduct)).handle(JavalinEndpointContext.of(c))
		);
		config.routes.put(
				"/warehouse/catalog/update",
				c -> EndpointHandler.of(new UpdateCatalogOperator(inventory::setCatalog), UpdateCatalogRequest.class).handle(JavalinEndpointContext.of(c))
		);
		config.routes.put(
				"/warehouse/products/update/{product_id}/{stocks}",
				c -> EndpointHandler.of(new UpdateProductOperator(inventory::setStocksOf)).handle(JavalinEndpointContext.of(c))
		);
		config.routes.delete(
				"/warehouse/products/delete/{product_id}",
				c -> EndpointHandler.of(new DiscontinueOperator(inventory::discontinue)).handle(JavalinEndpointContext.of(c))
		);
	}

	public void start() {
		server.start(port);
	}

	public void stop() {
		server.stop();
	}
}