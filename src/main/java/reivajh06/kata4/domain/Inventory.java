package reivajh06.kata4.domain;

import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.domain.model.ProductCategory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class Inventory {

	private final Map<UUID, Product> products;

	public Inventory() {
		this.products = new ConcurrentHashMap<>();
	}

	public synchronized Optional<Product> getProduct(UUID productId) {
		return Optional.ofNullable(products.get(productId));
	}

	public synchronized void setCatalog(List<Product> catalog) {
		products.clear();
		addAll(catalog);
	}

	public synchronized Map<UUID, Product> catalog(boolean allProducts) {
		return products.entrySet().stream()
				.filter(e -> allProducts || e.getValue().stocks() > 0)
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
	}

	public synchronized Map<UUID, Product> productsByCategory(ProductCategory category) {
		return catalog(false).entrySet().stream()
				.filter(e -> e.getValue().type() == category)
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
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
