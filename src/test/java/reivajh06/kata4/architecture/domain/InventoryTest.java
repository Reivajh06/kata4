package reivajh06.kata4.architecture.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.domain.model.ProductCategory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {

	private static final Product CLEAN_CODE = new Product("Clean Code", ProductCategory.BOOKS, "Prentice Hall");
	private static final Product LAPTOP = new Product("Laptop Pro 14", ProductCategory.COMPUTERS_AND_ACCESSORIES, "Nimbus");

	private Inventory inventory;

	@BeforeEach
	void setUp() {
		inventory = new Inventory();
		inventory.setCatalog(List.of(CLEAN_CODE, CLEAN_CODE, LAPTOP));
	}

	@Test
	void repeated_products_in_catalog_count_as_stock() {
		assertEquals(2, inventory.stocksOf(CLEAN_CODE));
		assertEquals(1, inventory.stocksOf(LAPTOP));
	}

	@Test
	void set_catalog_replaces_previous_catalog() {
		inventory.setCatalog(List.of(LAPTOP));

		assertEquals(List.of(LAPTOP), inventory.catalog(false));
		assertEquals(Inventory.NOT_SOLD, inventory.stocksOf(CLEAN_CODE));
	}

	@Test
	void unknown_product_is_not_sold() {
		Product unknown = new Product("Unknown", ProductCategory.BOOKS, "Nobody");

		assertEquals(Inventory.NOT_SOLD, inventory.stocksOf(unknown));
	}

	@Test
	void catalog_hides_products_without_stock_unless_all_are_requested() {
		inventory.modifyStocksOf(LAPTOP, 0);

		assertEquals(List.of(CLEAN_CODE), inventory.catalog(false));
		assertEquals(2, inventory.catalog(true).size());
	}

	@Test
	void products_by_category_only_returns_that_category() {
		assertEquals(List.of(CLEAN_CODE), inventory.productsByCategory(ProductCategory.BOOKS));
		assertTrue(inventory.productsByCategory(ProductCategory.FURNITURE).isEmpty());
	}

	@Test
	void modify_stocks_sets_the_new_amount() {
		assertTrue(inventory.modifyStocksOf(CLEAN_CODE, 10));

		assertEquals(10, inventory.stocksOf(CLEAN_CODE));
	}

	@Test
	void product_without_stock_can_be_restocked() {
		inventory.modifyStocksOf(CLEAN_CODE, 0);

		assertTrue(inventory.modifyStocksOf(CLEAN_CODE, 5));
		assertEquals(5, inventory.stocksOf(CLEAN_CODE));
	}

	@Test
	void modify_stocks_rejects_negative_amounts_and_unknown_products() {
		Product unknown = new Product("Unknown", ProductCategory.BOOKS, "Nobody");

		assertFalse(inventory.modifyStocksOf(CLEAN_CODE, -1));
		assertFalse(inventory.modifyStocksOf(unknown, 3));
		assertEquals(2, inventory.stocksOf(CLEAN_CODE));
	}

	@Test
	void discontinue_removes_the_product_only_once() {
		assertTrue(inventory.discontinue(CLEAN_CODE));
		assertFalse(inventory.discontinue(CLEAN_CODE));
		assertEquals(Inventory.NOT_SOLD, inventory.stocksOf(CLEAN_CODE));
	}
}
