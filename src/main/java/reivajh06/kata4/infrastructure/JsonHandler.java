package reivajh06.kata4.infrastructure;

public interface JsonHandler {

	<R> R deserialize(String json, Class<R> type);

	String serialize(Object object);
}
