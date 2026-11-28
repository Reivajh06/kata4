package reivajh06.kata4;

import reivajh06.kata4.infrastructure.WarehouseServer;

public class Main {

	public static void main(String[] args) {
		int port = args.length == 1 ? Integer.parseInt(args[0]) : 5001;
		WarehouseServer api = new WarehouseServer(port);
		api.start();
	}
}
