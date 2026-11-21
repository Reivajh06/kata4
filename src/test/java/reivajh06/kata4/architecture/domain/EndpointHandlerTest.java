package reivajh06.kata4.architecture.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reivajh06.kata4.infrastructure.EndpointHandler;
import reivajh06.kata4.infrastructure.HttpStatus;
import reivajh06.kata4.infrastructure.dtos.UpdateCatalogRequest;
import reivajh06.kata4.infrastructure.dtos.UpdateProductRequest;
import reivajh06.kata4.architecture.domain.model.Product;
import reivajh06.kata4.architecture.domain.model.ProductCategory;
import reivajh06.kata4.architecture.ports.EndpointContext;
import reivajh06.kata4.architecture.ports.JsonHandler;
import reivajh06.kata4.infrastructure.adapters.GsonJsonHandler;
import reivajh06.kata4.infrastructure.adapters.operators.*;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EndpointHandlerTest {

	private static final Product CLEAN_CODE = new Product("Clean Code", ProductCategory.BOOKS, "Prentice Hall");

	private final JsonHandler json = new GsonJsonHandler();
	private Inventory inventory;

	@BeforeEach
	void setUp() {
		inventory = new Inventory();
		inventory.setCatalog(List.of(CLEAN_CODE, CLEAN_CODE));
	}

	@Test
	void catalog_returns_200_with_the_products() {
		FakeContext ctx = new FakeContext();

		EndpointHandler.of(new ObtainCatalogOperator(inventory::catalog), json).handle(ctx);

		assertEquals(HttpStatus.OK, ctx.status);
		assertTrue(ctx.response.contains("Clean Code"));
	}

	@Test
	void catalog_with_all_query_param_includes_products_without_stock() {
		inventory.modifyStocksOf(CLEAN_CODE, 0);
		FakeContext ctx = new FakeContext().query("all", "true");

		EndpointHandler.of(new ObtainCatalogOperator(inventory::catalog), json).handle(ctx);

		assertTrue(ctx.response.contains("Clean Code"));
	}

	@Test
	void stocks_of_existing_product_returns_200() {
		FakeContext ctx = new FakeContext().path("Clean Code", "Prentice Hall", "BOOKS");

		EndpointHandler.of(new ObtainProductStocksOperator(inventory::stocksOf), json).handle(ctx);

		assertEquals(HttpStatus.OK, ctx.status);
		assertTrue(ctx.response.contains("\"stocks\": 2"));
	}

	@Test
	void stocks_of_unknown_product_returns_404() {
		FakeContext ctx = new FakeContext().path("Unknown", "Nobody", "BOOKS");

		EndpointHandler.of(new ObtainProductStocksOperator(inventory::stocksOf), json).handle(ctx);

		assertEquals(HttpStatus.NOT_FOUND, ctx.status);
	}

	@Test
	void stocks_with_unknown_category_returns_404() {
		FakeContext ctx = new FakeContext().path("Clean Code", "Prentice Hall", "NOPE");

		EndpointHandler.of(new ObtainProductStocksOperator(inventory::stocksOf), json).handle(ctx);

		assertEquals(HttpStatus.NOT_FOUND, ctx.status);
	}

	@Test
	void products_by_unknown_category_returns_404() {
		FakeContext ctx = new FakeContext();
		ctx.pathParams.put("category", "NOPE");

		EndpointHandler.of(new ProductsByCategoryOperator(inventory::productsByCategory), json).handle(ctx);

		assertEquals(HttpStatus.NOT_FOUND, ctx.status);
	}

	@Test
	void update_catalog_with_valid_body_replaces_the_catalog() {
		Product laptop = new Product("Laptop Pro 14", ProductCategory.COMPUTERS_AND_ACCESSORIES, "Nimbus");
		FakeContext ctx = new FakeContext().body(json.serialize(new UpdateCatalogRequest(List.of(laptop))));

		EndpointHandler.of(new UpdateCatalogOperator(inventory::setCatalog), UpdateCatalogRequest.class, json).handle(ctx);

		assertNotEquals(HttpStatus.BAD_REQUEST, ctx.status);
		assertEquals(List.of(laptop), inventory.catalog(false));
	}

	@Test
	void update_catalog_with_invalid_json_returns_400() {
		FakeContext ctx = new FakeContext().body("{oops");

		EndpointHandler.of(new UpdateCatalogOperator(inventory::setCatalog), UpdateCatalogRequest.class, json).handle(ctx);

		assertEquals(HttpStatus.BAD_REQUEST, ctx.status);
	}

	@Test
	void update_catalog_without_body_returns_400() {
		FakeContext ctx = new FakeContext();

		EndpointHandler.of(new UpdateCatalogOperator(inventory::setCatalog), UpdateCatalogRequest.class, json).handle(ctx);

		assertEquals(HttpStatus.BAD_REQUEST, ctx.status);
	}

	@Test
	void update_product_changes_its_stock() {
		FakeContext ctx = new FakeContext().body(json.serialize(new UpdateProductRequest(CLEAN_CODE, 9)));

		EndpointHandler.of(new UpdateProductOperator(inventory::modifyStocksOf), UpdateProductRequest.class, json).handle(ctx);

		assertEquals(9, inventory.stocksOf(CLEAN_CODE));
	}

	@Test
	void update_product_with_negative_stock_returns_400() {
		FakeContext ctx = new FakeContext().body(json.serialize(new UpdateProductRequest(CLEAN_CODE, -1)));

		EndpointHandler.of(new UpdateProductOperator(inventory::modifyStocksOf), UpdateProductRequest.class, json).handle(ctx);

		assertEquals(HttpStatus.BAD_REQUEST, ctx.status);
		assertEquals(2, inventory.stocksOf(CLEAN_CODE));
	}

	@Test
	void update_unknown_product_returns_404() {
		Product unknown = new Product("Unknown", ProductCategory.BOOKS, "Nobody");
		FakeContext ctx = new FakeContext().body(json.serialize(new UpdateProductRequest(unknown, 3)));

		EndpointHandler.of(new UpdateProductOperator(inventory::modifyStocksOf), UpdateProductRequest.class, json).handle(ctx);

		assertEquals(HttpStatus.NOT_FOUND, ctx.status);
	}

	@Test
	void discontinue_existing_product_removes_it() {
		FakeContext ctx = new FakeContext().path("Clean Code", "Prentice Hall", "BOOKS");

		EndpointHandler.of(new DiscontinueProductOperator(inventory::discontinue), json).handle(ctx);

		assertNotEquals(HttpStatus.NOT_FOUND, ctx.status);
		assertEquals(Inventory.NOT_SOLD, inventory.stocksOf(CLEAN_CODE));
	}

	@Test
	void discontinue_unknown_product_returns_404() {
		FakeContext ctx = new FakeContext().path("Unknown", "Nobody", "BOOKS");

		EndpointHandler.of(new DiscontinueProductOperator(inventory::discontinue), json).handle(ctx);

		assertEquals(HttpStatus.NOT_FOUND, ctx.status);
	}

	@Test
	void unexpected_exception_returns_500() {
		FakeContext ctx = new FakeContext();

		EndpointHandler.<Void, Object>of((c, input) -> { throw new IllegalStateException(); }, json).handle(ctx);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ctx.status);
	}

	@Test
	void error_responses_are_json_with_error_and_message() {
		FakeContext ctx = new FakeContext().path("Unknown", "Nobody", "BOOKS");

		EndpointHandler.of(new ObtainProductStocksOperator(inventory::stocksOf), json).handle(ctx);

		Map<?, ?> error = json.deserialize(ctx.response, Map.class);
		assertEquals("NOT_FOUND", error.get("error"));
		assertNotNull(error.get("message"));
	}

	private static class FakeContext implements EndpointContext {

		private final Map<String, String> pathParams = new java.util.HashMap<>();
		private final Map<String, List<String>> queryParams = new java.util.HashMap<>();
		private String body = "";
		private HttpStatus status;
		private String response;

		FakeContext path(String name, String brand, String category) {
			pathParams.putAll(Map.of("name", name, "brand", brand, "category", category));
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
		public void sendResponse(String body) {
			this.response = body;
		}
	}
}
