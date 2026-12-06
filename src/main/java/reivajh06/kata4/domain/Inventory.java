package reivajh06.kata4.domain;

import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.domain.model.ProductCategory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Inventory {

	public static final int NOT_SOLD = -1;

	private final Map<UUID, Product> products;

	public Inventory() {
		this.products = new ConcurrentHashMap<>();
	}

	public synchronized Map<UUID, Product> products() {
		return new HashMap<>(products);
	}

	public synchronized void setCatalog(List<Product> catalog) {
		products.clear();
		addAll(catalog);
	}

	public synchronized List<Product> catalog(boolean allProducts) {
		return products.values().stream()
				.filter(p -> allProducts || p.stocks() > 0)
				.toList();
	}

	public synchronized List<Product> productsByCategory(ProductCategory category) {
		return catalog(false).stream()
				.filter(p -> p.type() == category)
				.toList();
	}

	public synchronized int stocksOf(UUID productId) {
		return products.get(productId) == null ?
				NOT_SOLD
				: products.get(productId).stocks();
	}

	public synchronized UUID add(Product product) {
		UUID productId = UUID.randomUUID();
		products.put(productId, product);
		return productId;
	}

	public synchronized void addAll(List<Product> products) {
		products.forEach(this::add);
	}

	public synchronized boolean setStocksOf(UUID productId, int updatedStocks) {
		if(products.get(productId) == null || updatedStocks < 0) return false;

		Product oldProduct = products.get(productId);
		products.replace(
				productId,
				new Product(
						oldProduct.name(),
						oldProduct.type(),
						oldProduct.brand(),
						updatedStocks
				)
		);
		return true;
	}

	public synchronized boolean modifyStocksOf(UUID productId, int stocks) {
		if(products.get(productId) == null) return false;

		Product product = products.get(productId);

		return setStocksOf(productId, product.stocks() + stocks);
	}

	public synchronized boolean discontinue(UUID productId) {
		return products.remove(productId) != null;
	}
}
