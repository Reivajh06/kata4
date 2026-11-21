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

	public void add(Product product) {
		products.merge(product, 1, Integer::sum);
	}

	public void addAll(List<Product> products) {
		products.forEach(this::add);
	}

	public boolean remove(Product product) {
		return products.remove(product) != null;
	}
}
