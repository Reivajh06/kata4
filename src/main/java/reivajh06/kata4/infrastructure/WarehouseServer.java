package reivajh06.kata4.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;

public class WarehouseServer {

	 private final int port;
	 private final Javalin server;

	public WarehouseServer(int port) {
		this.port = port;
		server = Javalin.create(this::configureEndpoints);
	}

	private void configureEndpoints(JavalinConfig config) {
	}

	public void start() {

	}
}
