package reivajh06.kata4.architecture.domain.dtos;

import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.domain.model.ProductCategory;

import java.util.List;

public record UpdateCatalogRequest(ProductCategory category, List<Product> products) {
}
