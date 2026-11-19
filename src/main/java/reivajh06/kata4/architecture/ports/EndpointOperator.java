package reivajh06.kata4.architecture.ports;

public interface EndpointOperator<I, O> {

	O run(EndpointContext ctx, I input);

	I deserializeBody(String body);
}
