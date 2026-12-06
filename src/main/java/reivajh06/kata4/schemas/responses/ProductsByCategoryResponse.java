package reivajh06.kata4.schemas.responses;

import reivajh06.kata4.domain.model.Product;

import java.util.Map;
import java.util.UUID;

public record ProductsByCategoryResponse(
		Map<UUID, Product> products
) {
}
