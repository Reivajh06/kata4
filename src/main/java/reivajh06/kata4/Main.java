package reivajh06.kata4;

import reivajh06.kata4.javalin.WarehouseServer;

public class Main {

	public static void main(String[] args) {
		int port = args.length != 1 ? 5000 : Integer.parseInt(args[0]);
		WarehouseServer server = new WarehouseServer(port);
		server.start();
		Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
	}
}
