package reivajh06.kata4.architecture.ports;

import reivajh06.kata4.architecture.domain.HttpStatus;

import java.util.List;
import java.util.Map;

public interface EndpointContext {

	Map<String, String> pathParams();

	Map<String, List<String>> queryParams();

	String body();

	EndpointContext setStatus(HttpStatus status);

	void sendResponse(String body);
}
