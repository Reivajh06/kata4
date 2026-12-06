package reivajh06.kata4.javalin;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.staticfiles.Location;
import reivajh06.kata4.domain.Inventory;
import reivajh06.kata4.http.EndpointHandler;
import reivajh06.kata4.javalin.operators.DiscontinueOperator;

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

		config.routes.delete(
				"/warehouse/products/delete/{name}/{brand}/{category}",
				c -> EndpointHandler.of(new DiscontinueOperator(inventory::discontinue)).handle(JavalinEndpointContext.of(c))
		);
	}

	public void start() {
		server.start(port);
	}
}