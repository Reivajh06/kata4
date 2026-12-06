package reivajh06.kata4.domain;

import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.domain.model.ProductCategory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Inventory {

	public static final int NOT_SOLD = -1;

	private final Map<Product, Integer> products;

	public Inventory() {
		this.products = new ConcurrentHashMap<>();
	}

	public synchronized void setCatalog(List<Product> catalog) {
		products.clear();
		addAll(catalog);
	}

	public synchronized List<Product> catalog(boolean allProducts) {
		return products.keySet().stream()
				.filter(p -> allProducts || products.get(p) > 0)
				.toList();
	}

	public synchronized List<Product> productsByCategory(ProductCategory category) {
		return catalog(false).stream()
				.filter(p -> p.type() == category)
				.toList();
	}

	public synchronized int stocksOf(Product product) {
		return products.getOrDefault(product, NOT_SOLD);
	}

	public synchronized void add(Product product) {
		products.merge(product, 1, Integer::sum);
	}

	public synchronized void addAll(List<Product> products) {
		products.forEach(this::add);
	}

	public synchronized boolean modifyStocksOf(Product product, int stocks) {
		if(products.get(product) == null || stocks < 0) return false;

		products.replace(product, stocks);
		return true;
	}

	public synchronized boolean discontinue(Product product) {
		return products.remove(product) != null;
	}
}
