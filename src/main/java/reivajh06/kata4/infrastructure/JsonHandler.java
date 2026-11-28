package reivajh06.kata4.infrastructure;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class JsonHandler {

	private static final Gson GSON = new GsonBuilder()
			.serializeNulls()
			.setPrettyPrinting()
			.create();

	public static <R> R deserialize(String json, Class<R> type) {
		return GSON.fromJson(json, type);
	}

	public static String serialize(Object object) {
		return GSON.toJson(object);
	}
}
