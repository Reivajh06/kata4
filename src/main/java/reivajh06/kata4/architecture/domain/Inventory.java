package reivajh06.kata4.architecture.domain;

import reivajh06.kata4.architecture.domain.model.Product;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Inventory {

	private final Map<Product, Integer> products;

	public Inventory() {
		this.products = new ConcurrentHashMap<>();
	}

	public List<Product> catalog() {
		return products.keySet().stream()
				.filter(p -> products.get(p) > 0)
				.toList();
	}

	public int stockOf(Product product) {
		return products.getOrDefault(product, 0);
	}

	public void add(Product product) {
		products.merge(product, 1, Integer::sum);
	}

	public void addAll(List<Product> products) {
		products.forEach(this::add);
	}

	public boolean decreaseStock(Product product, int amount) {
		if(products.get(product) == null || amount <= 0) return false;
		if(products.get(product) - 1 < 0) return false;

		products.replace(product, products.get(product) - amount);
		return true;
	}

	public boolean discontinue(Product product) {
		return products.remove(product) != null;
	}
}
