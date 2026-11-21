package reivajh06.kata4.infrastructure.dtos;

import reivajh06.kata4.architecture.domain.model.Product;

public record UpdateProductRequest(Product product, int stock) {
}
