package reivajh06.kata4.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import reivajh06.kata4.architecture.ports.JsonHandler;

public class GsonJsonHandler implements JsonHandler {

	private final Gson gson = new GsonBuilder()
			.serializeNulls()
			.setPrettyPrinting()
			.create();

	@Override
	public <R> R deserialize(String json, Class<R> type) {
		return gson.fromJson(json, type);
	}

	@Override
	public String serialize(Object object) {
		return gson.toJson(object);
	}
}
