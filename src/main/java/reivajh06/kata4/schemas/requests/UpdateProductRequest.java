package reivajh06.kata4.schemas.requests;

import reivajh06.kata4.domain.model.Product;

public record UpdateProductRequest(
		Product product,
		int stocks
) {
}
