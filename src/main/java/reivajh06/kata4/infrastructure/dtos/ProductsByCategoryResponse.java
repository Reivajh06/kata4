package reivajh06.kata4.infrastructure.dtos;

import reivajh06.kata4.architecture.domain.model.Product;

import java.util.List;

public record ProductsByCategoryResponse(List<Product> products) {
}
