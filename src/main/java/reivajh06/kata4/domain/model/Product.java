package reivajh06.kata4.domain.model;

import java.util.UUID;

public record Product(
		UUID id,
		String name,
		ProductCategory category,
		String brand
) {
}
