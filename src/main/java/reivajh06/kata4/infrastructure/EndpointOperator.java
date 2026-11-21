package reivajh06.kata4.infrastructure;

public interface EndpointOperator<I, O> {

	O run(EndpointContext ctx, I input);
}
