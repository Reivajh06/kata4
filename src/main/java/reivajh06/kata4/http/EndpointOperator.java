package reivajh06.kata4.http;

public interface EndpointOperator<I, O> {

	O run(EndpointContext ctx, I input);
}
