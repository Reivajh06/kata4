<div align="center">

# Kata 4 · Warehouse web service with Javalin

**Expose the operations, keep the domain.**<br>
A small HTTP service that lists, filters, updates and discontinues the products of an in-memory warehouse inventory.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Javalin](https://img.shields.io/badge/Javalin-7.2-0A66C2?style=for-the-badge)
![JUnit](https://img.shields.io/badge/JUnit-5.11-25A162?style=for-the-badge&logo=junit5&logoColor=white)

![Tests](https://img.shields.io/badge/tests-32_passing-brightgreen?style=flat-square)
![Architecture](https://img.shields.io/badge/architecture-ports_%26_adapters-blueviolet?style=flat-square)
![Repetition](https://img.shields.io/badge/repetition-3_of_3-brightgreen?style=flat-square)

[Quick start](#build-and-run) · [HTTP contract](#http-contract) · [Demo](#short-demo) · [Tests](#verification-and-tests)

</div>

---

## Table of contents

| | Section | | Section |
| :-: | --- | :-: | --- |
| 1 | [Objective](#objective) | 6 | [HTTP contract](#http-contract) |
| 2 | [Requirements and dependencies](#requirements-and-dependencies) | 7 | [Short demo](#short-demo) |
| 3 | [Build and run](#build-and-run) | 8 | [Verification and tests](#verification-and-tests) |
| 4 | [The domain: a simple inventory](#the-domain-a-simple-inventory) | 9 | [Repetition history](#repetition-history) |
| 5 | [Architecture and design decisions](#architecture-and-design-decisions) | 10 | [Explanatory video](#explanatory-video) |

---

## Objective

A small HTTP service, built with **Javalin** and **Gson**, that exposes the operations of a warehouse inventory: list the catalog, filter it by category, get a product, replace the catalog, change a product's stock and discontinue a product.

The exercise practises **exposing Java operations as an HTTP service** while keeping a clean separation between:

- 🧱 the **domain**: what a warehouse is and what it can do
- 🌐 the **HTTP input**: routes, path and query parameters, bodies, status codes
- 🔄 the **JSON conversion**

The inventory is deliberately simple, so the focus stays on the HTTP contract: routes, methods, validation, status codes and JSON responses.

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## Requirements and dependencies

| Requirement or dependency | Version | Purpose |
| --- | :-: | --- |
| JDK | `21+` | Compile and run the service |
| Apache Maven | `3.9+` | Resolve dependencies, compile, and run tests |
| `io.javalin:javalin` | `7.2.4` | HTTP server and routing |
| `com.google.code.gson:gson` | `2.15.0` | JSON (de)serialization |
| `org.slf4j:slf4j-simple` | `2.0.20` | Javalin logging |
| `org.junit.jupiter:junit-jupiter` | `5.11.4` | Unit tests |

All dependencies are declared in [`pom.xml`](pom.xml). Maven downloads them on the first execution.

> [!NOTE]
> No database is needed. The inventory lives in memory, so its data is lost when the server stops.

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## Build and run

| Goal | Command |
| --- | --- |
| Compile | `mvn compile` |
| Run on the default port (5000) | `mvn exec:java -Dexec.mainClass=reivajh06.kata4.Main` |
| Run on another port | `mvn exec:java -Dexec.mainClass=reivajh06.kata4.Main -Dexec.args="8080"` |
| Run all tests | `mvn test` |

```bash
mvn compile
mvn exec:java -Dexec.mainClass=reivajh06.kata4.Main
```

**IntelliJ IDEA:** run `reivajh06.kata4.Main`. A shutdown hook stops the server when the JVM exits (for example with Ctrl+C).

Once running:

| | URL |
| --- | --- |
| 🔌 API base URL | `http://localhost:5000/warehouse` |
| 🖥️ Web page to try the API | `http://localhost:5000/` |

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## The domain: a simple inventory

```java
record Product(String name, ProductCategory type, String brand, int stocks)
enum ProductCategory { ELECTRONICS, BOOKS, VIDEO_GAMES, FURNITURE, PET_SUPPLIES, ... }
```

- Every product is identified by a **UUID** that the inventory assigns when the product is added. The id is not part of `Product`: `Inventory` keeps a `Map<UUID, Product>`, so the identity belongs to the warehouse, not to the product.
- Each product carries its own stock (`stocks`).
- The catalog only lists products **with stock**, unless `?all=true` is requested.
- Replacing the catalog gives every product a new id.
- Looking up an unknown id returns an empty `Optional`, never a magic value.
- Discontinuing a product removes it from the warehouse.

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## Architecture and design decisions

Dependencies only point **inward**: the domain imports nothing from the other layers, and only the `javalin` package imports Javalin. Gson is only imported by `JsonHandler`.

```mermaid
flowchart LR
    subgraph Adapter["javalin (adapter)"]
        Server[WarehouseServer]
        Ctx[JavalinEndpointContext]
        Ops["operators/*Operator"]
    end
    subgraph Contract["http + schemas (contract)"]
        Port1["EndpointContext (port)"]
        Port2["EndpointOperator (port)"]
        Handler[EndpointHandler]
        Vocab["HttpStatus, EndpointException"]
        Schemas["schemas/requests, schemas/responses"]
    end
    subgraph Domain[domain]
        Inv[Inventory]
        Prod[Product]
        Cat[ProductCategory]
    end
    Adapter --> Contract --> Domain
```

| Package | Classes | Role |
| --- | --- | --- |
| `domain` | `Inventory`, `Product`, `ProductCategory` | Warehouse rules: ids, stock, catalog filters, discontinuing. No HTTP or JSON. |
| `http` | `EndpointContext`, `EndpointOperator` | **Ports**: read a request and write a response; run one operation. `EndpointContext.uuidPathParam` turns a malformed or missing id into a `400`. |
| `http` | `EndpointHandler` | Runs any operator the same way: parses the body into the expected request, serializes the result, maps errors to status codes (`400`, `404`, `500`) and logs every request. |
| `http` | `HttpStatus`, `EndpointException` | The vocabulary of the contract: status codes and errors. |
| `schemas` | `UpdateCatalogRequest`, `*Response` | Request and response shapes. |
| `javalin` | `JavalinEndpointContext` | `EndpointContext` on top of Javalin's `Context`. Sends every body as `application/json`. |
| `javalin` | `WarehouseServer` | Composition: creates the `Inventory`, registers the routes and connects each one to its operator. |
| `javalin/operators` | `*Operator` | Input adapters, one per route. Each reads its parameters, validates them and calls one domain function. |
| root | `JsonHandler`, `Main` | Gson (de)serialization; entry point. |

### Operators depend on one operation

The operators receive the domain operation as a function (`inventory::getProduct`, `inventory::discontinue`, …), so each operator depends only on the operation it uses, and the tests run them without starting Javalin.

```mermaid
flowchart LR
    A[HTTP request] --> B[JavalinEndpointContext]
    B --> C[EndpointHandler]
    C --> D["*Operator"]
    D --> E["inventory::operation"]
    E --> F[Response DTO]
    F --> G[JsonHandler]
    G --> H[JSON response]
```

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## HTTP contract

Base URL: `http://localhost:5000/warehouse`. Every response with a body is `application/json`. Product ids are UUIDs, and they are returned as the keys of the catalog.

| Method | Route | Input | Success | Errors |
| --- | --- | --- | --- | --- |
| `GET` | `/catalog` | optional query `?all=true` | `200` + `{ "products": { id: Product } }` | — |
| `GET` | `/catalog/{category}` | category in UPPER_CASE, e.g. `BOOKS` | `200` + `{ "products": { id: Product } }` | `404` unknown category |
| `GET` | `/products/{product_id}` | product UUID | `200` + `{ "product": Product }` | `400` malformed id, `404` unknown id |
| `PUT` | `/catalog/update` | body `{ "products": [Product, ...] }` | `200`, empty body | `400` invalid JSON or missing body |
| `PUT` | `/products/update/{product_id}/{stocks}` | product UUID, new stock | `200`, empty body | `400` malformed id, non-numeric or negative stock; `404` unknown id |
| `DELETE` | `/products/delete/{product_id}` | product UUID | `200`, empty body | `400` malformed id, `404` unknown id |

Errors always use the same shape:

```json
{
  "error": "BAD_REQUEST",
  "message": "abc is not a valid product_id"
}
```

> [!IMPORTANT]
> Any unexpected error returns `500`.

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## Short demo

> [!TIP]
> The quickest demonstration is the web page at `http://localhost:5000/`: **Load sample inventory** fills the warehouse through `PUT /catalog/update`, and every endpoint card shows its route, status code and JSON response. The `+`, `−` and **Discontinue** buttons of the table call the same endpoints.

The same flow with `curl` (Git Bash; on PowerShell the command is `curl.exe`), on a freshly started server on the default port 5000.

**1. Fill the catalog**

```bash
curl -i -X PUT http://localhost:5000/warehouse/catalog/update \
  -d '{"products":[
        {"name":"Refactoring","type":"BOOKS","brand":"Addison-Wesley","stocks":9},
        {"name":"Dog Chew Toy","type":"PET_SUPPLIES","brand":"Barkley","stocks":0}]}'
```
```
HTTP/1.1 200 OK
```

**2. List the catalog and pick an id**

```bash
curl http://localhost:5000/warehouse/catalog
```
```json
{
  "products": {
    "7c9e6679-7425-40de-944b-e07fc1f90ae7": {
      "name": "Refactoring",
      "type": "BOOKS",
      "brand": "Addison-Wesley",
      "stocks": 9
    }
  }
}
```

Ids are random, so they differ on every run. *Dog Chew Toy* has no stock, so it only appears with `?all=true`.

**3. Change the stock, then read the product**

```bash
ID=7c9e6679-7425-40de-944b-e07fc1f90ae7
curl -i -X PUT http://localhost:5000/warehouse/products/update/$ID/3
curl http://localhost:5000/warehouse/products/$ID
```
```json
{
  "product": {
    "name": "Refactoring",
    "type": "BOOKS",
    "brand": "Addison-Wesley",
    "stocks": 3
  }
}
```

<details>
<summary><b>4. Invalid requests</b></summary>

<br>

| Request | Response |
| --- | --- |
| `GET /products/abc` | `400 BAD_REQUEST`: `abc is not a valid product_id` |
| `GET /products/{unknown uuid}` | `404 NOT_FOUND`: `Product of id {uuid} is not sold. ...` |
| `GET /catalog/NOPE` | `404 NOT_FOUND`: `Category NOPE is either not supported or is misspelled` |
| `PUT /products/update/$ID/-1` | `400 BAD_REQUEST`: negative stock |
| `PUT /products/update/$ID/ten` | `400 BAD_REQUEST`: invalid stock format |
| `PUT /products/update/{unknown uuid}/3` | `404 NOT_FOUND`: `Failed to update product with id {uuid} ... as the product has not been found` |
| `PUT /catalog/update` with body `{oops` | `400 BAD_REQUEST`: `Request body is not valid JSON` |
| `PUT /catalog/update` with no body | `400 BAD_REQUEST`: `Request body is required` |
| `DELETE /products/delete/$ID` twice | second time `404 NOT_FOUND`: `Product of id $ID is already discontinued or has never been sold` |

Every error message names the value that was wrong (the id, the category or the malformed text), so the client can tell which part of the request failed.

</details>

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## Verification and tests

### Automated verification

`mvn test` runs **32 tests**, all passing. None of them start the server.

| Test suite | Tests | Main checks |
| --- | :-: | --- |
| `InventoryTest` | 15 | Ids (identical products get different ids, unknown ids find nothing), the catalog as a copy keyed by id, hiding products without stock, the category filter, setting and modifying stock (negative amounts, unknown ids) and discontinuing |
| `EndpointHandlerTest` | 17 | Every operator through `EndpointHandler` with a fake `EndpointContext`: the status code of each valid and invalid case (`200`, `400`, `404`, `500`), malformed and missing ids on every id route, and error bodies containing `error` and a `message` that names the offending value |

> [!NOTE]
> The wording of the error messages is not asserted, only that each message points at what was wrong.

### Manual verification

The [short demo](#short-demo) against a live server, checking the status code and the JSON body of each call, plus the web page.

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## Repetition history

Each repetition rebuilds the same service, keeping the domain, the operations and the separation of responsibilities.

| Tag | Variation |
| --- | --- |
| [`v1.0.0`](https://github.com/Reivajh06/kata4/tree/v1.0.0) | First version. Products are identified by name, brand and category in every route; the inventory stores `Map<Product, Integer>`. |
| [`v2.0.0`](https://github.com/Reivajh06/kata4/tree/v2.0.0) | Products are identified by a UUID assigned by the inventory, so single-product routes take one id (`/products/{product_id}`) instead of three path parameters. Stock moves into `Product`, the catalog is returned as a map keyed by id, lookups return `Optional` instead of a `-1` sentinel, and malformed ids return `400`. New sample data in the web page. |
| [`v3.0.0`](https://github.com/Reivajh06/kata4/tree/v3.0.0) | Validation messages rewritten. The "unknown product" message no longer refers to v1's name, brand and category, and every `404` for an id now includes that id. The tests assert that each error message names the offending value, so the messages are part of the tested contract. |

| Repetition | Status |
| :-: | --- |
| 1 | ✅ Tag [`v1.0.0`](https://github.com/Reivajh06/kata4/tree/v1.0.0) |
| 2 | ✅ Tag [`v2.0.0`](https://github.com/Reivajh06/kata4/tree/v2.0.0) |
| 3 | ✅ Tag [`v3.0.0`](https://github.com/Reivajh06/kata4/tree/v3.0.0) |

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>

## Explanatory video

> [!WARNING]
> **Video link: pending publication.** The video must last no more than **7 minutes**, and its link must be added here before final submission.

<p align="right"><a href="#kata-4--warehouse-web-service-with-javalin">↑ Back to top</a></p>
