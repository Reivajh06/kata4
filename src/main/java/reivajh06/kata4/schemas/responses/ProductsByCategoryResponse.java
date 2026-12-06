package reivajh06.kata4.schemas.responses;

import reivajh06.kata4.domain.model.Product;

import java.util.List;

public record ProductsByCategoryResponse(
		List<Product> products
) {
}
