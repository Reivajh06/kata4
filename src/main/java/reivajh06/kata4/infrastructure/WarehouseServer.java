package reivajh06.kata4.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import reivajh06.kata4.architecture.domain.EndpointHandler;
import reivajh06.kata4.architecture.domain.Inventory;
import reivajh06.kata4.architecture.ports.JsonHandler;
import reivajh06.kata4.infrastructure.adapters.JavalinEndpointContext;
import reivajh06.kata4.infrastructure.adapters.operators.ObtainCatalogOperator;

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
		config.routes.get("/warehouse/catalog", c -> EndpointHandler.of(new ObtainCatalogOperator(inventory::catalog), jsonHandler).handle(JavalinEndpointContext.of(c)));
	}

	public void start() {
		server.start(port);
	}
}
