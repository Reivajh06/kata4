package reivajh06.kata4.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.domain.model.ProductCategory;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {

	private static final Product REFACTORING = new Product("Refactoring", ProductCategory.BOOKS, "Addison-Wesley", 9);
	private static final Product MOUSE = new Product("Wireless Mouse", ProductCategory.COMPUTERS_AND_ACCESSORIES, "Glide", 15);
	private static final Product CHEW_TOY = new Product("Dog Chew Toy", ProductCategory.PET_SUPPLIES, "Barkley", 0);

	private Inventory inventory;
	private UUID refactoringId;

	@BeforeEach
	void setUp() {
		inventory = new Inventory();
		refactoringId = inventory.add(REFACTORING);
		inventory.add(MOUSE);
		inventory.add(CHEW_TOY);
	}

	@Test
	void add_returns_an_id_that_finds_the_product() {
		assertEquals(REFACTORING, inventory.getProduct(refactoringId).orElseThrow());
	}

	@Test
	void unknown_id_finds_no_product() {
		assertTrue(inventory.getProduct(UUID.randomUUID()).isEmpty());
	}

	@Test
	void identical_products_get_different_ids() {
		inventory.setCatalog(List.of(REFACTORING, REFACTORING));

		assertEquals(2, inventory.catalog(true).size());
	}

	@Test
	void set_catalog_replaces_previous_products() {
		inventory.setCatalog(List.of(MOUSE));

		assertTrue(inventory.getProduct(refactoringId).isEmpty());
		assertEquals(List.of(MOUSE), List.copyOf(inventory.catalog(true).values()));
	}

	@Test
	void catalog_hides_products_without_stock() {
		Map<UUID, Product> catalog = inventory.catalog(false);

		assertEquals(2, catalog.size());
		assertFalse(catalog.containsValue(CHEW_TOY));
	}

	@Test
	void catalog_with_all_includes_products_without_stock() {
		assertTrue(inventory.catalog(true).containsValue(CHEW_TOY));
	}

	@Test
	void catalog_keeps_each_product_with_its_id() {
		assertEquals(REFACTORING, inventory.catalog(false).get(refactoringId));
	}

	@Test
	void catalog_is_a_copy() {
		inventory.catalog(true).clear();

		assertEquals(3, inventory.catalog(true).size());
	}

	@Test
	void products_by_category_keeps_only_that_category_with_ids() {
		Map<UUID, Product> books = inventory.productsByCategory(ProductCategory.BOOKS);

		assertEquals(Map.of(refactoringId, REFACTORING), books);
	}

	@Test
	void products_by_category_hides_products_without_stock() {
		assertTrue(inventory.productsByCategory(ProductCategory.PET_SUPPLIES).isEmpty());
	}

	@Test
	void set_stocks_changes_the_stock() {
		assertTrue(inventory.setStocksOf(refactoringId, 3));

		assertEquals(3, inventory.getProduct(refactoringId).orElseThrow().stocks());
	}

	@Test
	void set_stocks_rejects_negative_amounts_and_unknown_ids() {
		assertFalse(inventory.setStocksOf(refactoringId, -1));
		assertFalse(inventory.setStocksOf(UUID.randomUUID(), 3));
		assertEquals(9, inventory.getProduct(refactoringId).orElseThrow().stocks());
	}

	@Test
	void modify_stocks_adds_to_the_current_stock() {
		assertTrue(inventory.modifyStocksOf(refactoringId, -4));

		assertEquals(5, inventory.getProduct(refactoringId).orElseThrow().stocks());
	}

	@Test
	void modify_stocks_cannot_go_below_zero() {
		assertFalse(inventory.modifyStocksOf(refactoringId, -10));
		assertFalse(inventory.modifyStocksOf(UUID.randomUUID(), 1));
	}

	@Test
	void discontinue_removes_the_product_once() {
		assertTrue(inventory.discontinue(refactoringId));
		assertFalse(inventory.discontinue(refactoringId));
		assertTrue(inventory.getProduct(refactoringId).isEmpty());
	}
}
