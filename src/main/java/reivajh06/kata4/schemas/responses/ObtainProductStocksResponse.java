package reivajh06.kata4.schemas.responses;

import reivajh06.kata4.domain.model.Product;

public record ObtainProductStocksResponse(
		Product product,
		int stocks
) {
}
