package reivajh06.kata4.schemas.requests;

import java.util.UUID;

public record UpdateProductRequest(
		UUID productId,
		int stocks
) {
}
