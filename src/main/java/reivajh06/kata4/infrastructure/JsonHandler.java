package reivajh06.kata4.architecture.ports;

public interface JsonHandler {

	<R> R deserialize(String json, Class<R> type);

	String serialize(Object object);
}
