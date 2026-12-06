package reivajh06.kata4.domain.model;

public record Product(
		String name,
		ProductCategory type,
		String brand,
		int stocks
) {
}
