package reivajh06.kata4.architecture.domain.dtos;

import reivajh06.kata4.architecture.domain.model.Product;

public record ProductResponse(Product product, int stocks) {
}
