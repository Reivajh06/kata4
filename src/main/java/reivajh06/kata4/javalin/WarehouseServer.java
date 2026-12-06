package reivajh06.kata4.javalin;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.staticfiles.Location;
import reivajh06.kata4.domain.Inventory;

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
	}

	public void start() {
		server.start(port);
	}
}