package reivajh06.kata4.schemas.requests;

import reivajh06.kata4.domain.model.Product;

import java.util.List;

public record UpdateCatalogRequest(
	List<Product> products
) {
}
