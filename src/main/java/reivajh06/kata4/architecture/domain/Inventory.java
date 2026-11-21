package reivajh06.kata4.architecture.domain;

import reivajh06.kata4.architecture.domain.model.Product;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Inventory {

	public static final int NOT_SOLD = -1;

	private final Map<Product, Integer> products;

	public Inventory() {
		this.products = new ConcurrentHashMap<>();
	}

	public void setCatalog(List<Product> catalog) {
		products.clear();
		addAll(catalog);
	}

	public List<Product> catalog() {
		return products.keySet().stream()
				.filter(p -> products.get(p) > 0)
				.toList();
	}

	public boolean isProductSold(String productName) {
		return products.entrySet().stream()
				.anyMatch(e -> e.getKey().name().equals(productName));
	}

	public int stocksOf(Product product) {
		return products.getOrDefault(product, 0);
	}

	public void add(Product product) {
		products.merge(product, 1, Integer::sum);
	}

	public void addAll(List<Product> products) {
		products.forEach(this::add);
	}

	public boolean modifyStocksOf(Product product, int stocks) {
		if(products.get(product) == null || stocks < 0) return false;
		if(products.get(product) - 1 < 0) return false;

		products.replace(product, stocks);
		return true;
	}

	public boolean discontinue(Product product) {
		return products.remove(product) != null;
	}
}
