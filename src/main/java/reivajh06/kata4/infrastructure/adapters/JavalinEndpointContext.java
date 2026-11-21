package reivajh06.kata4.infrastructure.adapters;

import io.javalin.http.Context;
import reivajh06.kata4.architecture.domain.HttpStatus;
import reivajh06.kata4.architecture.ports.EndpointContext;

import java.util.List;
import java.util.Map;

public class JavalinEndpointContext implements EndpointContext {

	public static JavalinEndpointContext of(Context context) {
		return new JavalinEndpointContext(context);
	}

	private final Context context;

	private JavalinEndpointContext(Context context) {
		this.context = context;
	}

	@Override
	public Map<String, String> pathParams() {
		return context.pathParamMap();
	}

	@Override
	public Map<String, List<String>> queryParams() {
		return context.queryParamMap();
	}

	@Override
	public String body() {
		return context.body();
	}

	@Override
	public EndpointContext setStatus(HttpStatus status) {
		context.status(status.code());
		return this;
	}

	@Override
	public void sendResponse(String body) {
		context.contentType("application/json").result(body);
	}
}
