package reivajh06.kata4.http;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reivajh06.kata4.domain.Inventory;
import reivajh06.kata4.domain.model.Product;
import reivajh06.kata4.domain.model.ProductCategory;
import reivajh06.kata4.javalin.operators.*;
import reivajh06.kata4.schemas.requests.UpdateCatalogRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EndpointHandlerTest {

	private static final Product REFACTORING = new Product("Refactoring", ProductCategory.BOOKS, "Addison-Wesley", 9);
	private static final Product CHEW_TOY = new Product("Dog Chew Toy", ProductCategory.PET_SUPPLIES, "Barkley", 0);

	private Inventory inventory;
	private UUID refactoringId;
	private UUID chewToyId;

	@BeforeEach
	void setUp() {
		inventory = new Inventory();
		refactoringId = inventory.add(REFACTORING);
		chewToyId = inventory.add(CHEW_TOY);
	}

	@Test
	void catalog_returns_200_with_products_keyed_by_id() {
		FakeContext ctx = new FakeContext();

		EndpointHandler.of(new ObtainCatalogOperator(inventory::catalog)).handle(ctx);

		assertEquals(HttpStatus.OK, ctx.status);
		assertTrue(ctx.response.contains(refactoringId.toString()));
		assertTrue(ctx.response.contains("Refactoring"));
		assertFalse(ctx.response.contains(chewToyId.toString()));
	}

	@Test
	void catalog_with_all_query_param_includes_products_without_stock() {
		FakeContext ctx = new FakeContext().query("all", "true");

		EndpointHandler.of(new ObtainCatalogOperator(inventory::catalog)).handle(ctx);

		assertTrue(ctx.response.contains(chewToyId.toString()));
	}

	@Test
	void products_by_category_returns_200_with_ids() {
		FakeContext ctx = new FakeContext().path("category", "BOOKS");

		EndpointHandler.of(new ProductsByCategoryOperator(inventory::productsByCategory)).handle(ctx);

		assertEquals(HttpStatus.OK, ctx.status);
		assertTrue(ctx.response.contains(refactoringId.toString()));
	}

	@Test
	void products_by_unknown_category_returns_404() {
		FakeContext ctx = new FakeContext().path("category", "NOPE");

		EndpointHandler.of(new ProductsByCategoryOperator(inventory::productsByCategory)).handle(ctx);

		assertError(ctx, HttpStatus.NOT_FOUND, "NOPE");
	}

	@Test
	void product_by_id_returns_200_with_the_product() {
		FakeContext ctx = new FakeContext().path("product_id", refactoringId.toString());

		EndpointHandler.of(new ObtainProductOperator(inventory::getProduct)).handle(ctx);

		assertEquals(HttpStatus.OK, ctx.status);
		assertTrue(ctx.response.contains("Refactoring"));
	}

	@Test
	void product_by_unknown_id_returns_404() {
		String unknownId = UUID.randomUUID().toString();
		FakeContext ctx = new FakeContext().path("product_id", unknownId);

		EndpointHandler.of(new ObtainProductOperator(inventory::getProduct)).handle(ctx);

		assertError(ctx, HttpStatus.NOT_FOUND, unknownId);
	}

	@Test
	void update_catalog_replaces_the_products() {
		FakeContext ctx = new FakeContext().body("""
				{"products":[{"name":"Yoga Mat","type":"SPORTS_AND_OUTDOORS","brand":"Balance","stocks":10}]}""");

		EndpointHandler.of(new UpdateCatalogOperator(inventory::setCatalog), UpdateCatalogRequest.class).handle(ctx);

		assertNull(ctx.response);
		assertEquals(List.of(new Product("Yoga Mat", ProductCategory.SPORTS_AND_OUTDOORS, "Balance", 10)),
				List.copyOf(inventory.catalog(true).values()));
	}

	@Test
	void update_catalog_with_invalid_json_returns_400() {
		FakeContext ctx = new FakeContext().body("{oops");

		EndpointHandler.of(new UpdateCatalogOperator(inventory::setCatalog), UpdateCatalogRequest.class).handle(ctx);

		assertError(ctx, HttpStatus.BAD_REQUEST);
	}

	@Test
	void update_catalog_without_body_returns_400() {
		FakeContext ctx = new FakeContext();

		EndpointHandler.of(new UpdateCatalogOperator(inventory::setCatalog), UpdateCatalogRequest.class).handle(ctx);

		assertError(ctx, HttpStatus.BAD_REQUEST);
	}

	@Test
	void update_product_sets_the_stock() {
		FakeContext ctx = new FakeContext().path("product_id", refactoringId.toString()).path("stocks", "3");

		EndpointHandler.of(new UpdateProductOperator(inventory::setStocksOf)).handle(ctx);

		assertNull(ctx.response);
		assertEquals(3, inventory.getProduct(refactoringId).orElseThrow().stocks());
	}

	@Test
	void update_product_with_negative_stock_returns_400() {
		FakeContext ctx = new FakeContext().path("product_id", refactoringId.toString()).path("stocks", "-1");

		EndpointHandler.of(new UpdateProductOperator(inventory::setStocksOf)).handle(ctx);

		assertError(ctx, HttpStatus.BAD_REQUEST);
	}

	@Test
	void update_product_with_non_numeric_stock_returns_400() {
		FakeContext ctx = new FakeContext().path("product_id", refactoringId.toString()).path("stocks", "ten");

		EndpointHandler.of(new UpdateProductOperator(inventory::setStocksOf)).handle(ctx);

		assertError(ctx, HttpStatus.BAD_REQUEST);
	}

	@Test
	void update_unknown_product_returns_404() {
		String unknownId = UUID.randomUUID().toString();
		FakeContext ctx = new FakeContext().path("product_id", unknownId).path("stocks", "3");

		EndpointHandler.of(new UpdateProductOperator(inventory::setStocksOf)).handle(ctx);

		assertError(ctx, HttpStatus.NOT_FOUND, unknownId);
	}

	@Test
	void discontinue_removes_the_product_and_second_time_returns_404() {
		FakeContext first = new FakeContext().path("product_id", refactoringId.toString());
		FakeContext second = new FakeContext().path("product_id", refactoringId.toString());

		EndpointHandler.of(new DiscontinueOperator(inventory::discontinue)).handle(first);
		EndpointHandler.of(new DiscontinueOperator(inventory::discontinue)).handle(second);

		assertNull(first.response);
		assertTrue(inventory.getProduct(refactoringId).isEmpty());
		assertError(second, HttpStatus.NOT_FOUND, refactoringId.toString());
	}

	@Test
	void malformed_product_id_returns_400_on_every_id_route() {
		FakeContext product = new FakeContext().path("product_id", "abc");
		FakeContext update = new FakeContext().path("product_id", "abc").path("stocks", "3");
		FakeContext discontinue = new FakeContext().path("product_id", "abc");

		EndpointHandler.of(new ObtainProductOperator(inventory::getProduct)).handle(product);
		EndpointHandler.of(new UpdateProductOperator(inventory::setStocksOf)).handle(update);
		EndpointHandler.of(new DiscontinueOperator(inventory::discontinue)).handle(discontinue);

		assertError(product, HttpStatus.BAD_REQUEST, "abc");
		assertError(update, HttpStatus.BAD_REQUEST, "abc");
		assertError(discontinue, HttpStatus.BAD_REQUEST, "abc");
	}

	@Test
	void missing_product_id_returns_400() {
		FakeContext ctx = new FakeContext();

		EndpointHandler.of(new ObtainProductOperator(inventory::getProduct)).handle(ctx);

		assertError(ctx, HttpStatus.BAD_REQUEST);
	}

	@Test
	void unexpected_domain_failure_returns_500() {
		FakeContext ctx = new FakeContext();

		EndpointHandler.of(new ObtainCatalogOperator(all -> { throw new IllegalStateException("boom"); })).handle(ctx);

		assertError(ctx, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	private static void assertError(FakeContext ctx, HttpStatus status) {
		assertEquals(status, ctx.status);
		assertTrue(ctx.response.contains("\"error\""));
		assertTrue(ctx.response.contains("\"message\""));
	}

	// The wording is free; the message only has to name the value the client got wrong.
	private static void assertError(FakeContext ctx, HttpStatus status, String offendingValue) {
		assertError(ctx, status);
		assertTrue(ctx.response.contains(offendingValue), () -> "message should mention " + offendingValue + ": " + ctx.response);
	}

	private static class FakeContext implements EndpointContext {

		private final Map<String, String> pathParams = new HashMap<>();
		private final Map<String, List<String>> queryParams = new HashMap<>();
		private String body = "";
		private HttpStatus status;
		private String response;

		FakeContext path(String key, String value) {
			pathParams.put(key, value);
			return this;
		}

		FakeContext query(String key, String value) {
			queryParams.put(key, List.of(value));
			return this;
		}

		FakeContext body(String body) {
			this.body = body;
			return this;
		}

		@Override
		public Map<String, String> pathParams() {
			return pathParams;
		}

		@Override
		public Map<String, List<String>> queryParams() {
			return queryParams;
		}

		@Override
		public String body() {
			return body;
		}

		@Override
		public EndpointContext setStatus(HttpStatus status) {
			this.status = status;
			return this;
		}

		@Override
		public void sendResponse(String response) {
			this.response = response;
		}
	}
}
