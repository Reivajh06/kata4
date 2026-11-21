package reivajh06.kata4;

import reivajh06.kata4.infrastructure.WarehouseServer;
import reivajh06.kata4.infrastructure.adapters.GsonJsonHandler;

public class Main {

	static void main(String[] args) {
		int port = args.length == 1 ? Integer.parseInt(args[0]) : 5001;
		WarehouseServer api = new WarehouseServer(port, new GsonJsonHandler());
		api.start();
	}
}
