# Kata 4 · Warehouse web service with Javalin

A small HTTP service, built with **Javalin** and **Gson**, that exposes the operations of a warehouse inventory: list the catalog, filter it by category, check a product's stock, replace the catalog, change a product's stock and discontinue a product.

## Goal

The goal of the kata is to practise **exposing Java operations as an HTTP service** while keeping a clean separation between:

- the **domain** (what a warehouse is and what it can do),
- the **HTTP input** (routes, path/query parameters, bodies, status codes),
- the **JSON conversion**.

The inventory is deliberately simple, so the focus stays on the HTTP contract: routes, methods, validation, status codes and JSON responses.

## Requirements

| Tool | Version |
|---|---|
| JDK | 21 |
| Maven | 3.9+ |

Dependencies (declared in `pom.xml`):

| Dependency | Version | Use |
|---|---|---|
| `io.javalin:javalin` | 7.2.4 | HTTP server and routing |
| `com.google.code.gson:gson` | 2.15.0 | JSON (de)serialization |
| `org.slf4j:slf4j-simple` | 2.0.20 | Javalin logging |
| `org.junit.jupiter:junit-jupiter` | 5.11.4 | Unit tests |

## Build and run

```bash
mvn compile
mvn exec:java -Dexec.mainClass=reivajh06.kata4.Main
```

The service listens on **port 5001** by default. Pass another port as the only argument:

```bash
mvn exec:java -Dexec.mainClass=reivajh06.kata4.Main -Dexec.args="8080"
```

You can also run `reivajh06.kata4.Main` from IntelliJ IDEA.

Once running:

- API base URL: `http://localhost:5001/warehouse`
- Web page to try the API: `http://localhost:5001/`

Run the tests:

```bash
mvn test
```

## The domain: a simple inventory

```java
record Product(String name, ProductCategory type, String brand)
enum ProductCategory { BOOKS, ELECTRONICS, VIDEO_GAMES, FURNITURE, ... }
```

- A product is **identified by its name, brand and category**. The three appear in the routes that act on a single product.
- `Inventory` keeps a `Map<Product, Integer>` in memory: each product and its stock.
- Adding the same product several times to the catalog adds one unit of stock per entry.
- The catalog only lists products **with stock**, unless `?all=true` is requested.
- Discontinuing a product removes it from the warehouse.

The data lives in memory, so it is lost when the server stops.

## Architecture: three layers, ports and adapters

The service is split into three layers. Each one answers a single question:

| Layer | Question it answers | Knows about |
|---|---|---|
| **Domain** | What is a warehouse and what can it do? | Nothing outside itself |
| **API (HTTP contract)** | What does the service promise its clients? | HTTP concepts (routes, status codes, DTOs), but no framework |
| **Technology adapters** | Which libraries carry out that contract? | Javalin, Gson |

Dependencies only point **inward**. The domain imports nothing from the other layers, and the API layer never imports Javalin or Gson.

```
Technology adapters   ──▶   API (HTTP contract)        ──▶   Domain
────────────────────        ─────────────────────────        ───────────────
JavalinEndpointContext      EndpointContext   (port)         Inventory
WarehouseServer             EndpointOperator  (port)         Product
                            EndpointHandler                  ProductCategory
                            JsonHandler (Gson)
                            *Operator
                            HttpStatus, ApiException, DTOs

──▶  "depends on"
```

### Domain: `architecture/domain`

`Inventory`, `Product`, `ProductCategory`.

This layer holds the warehouse rules: stock counting, filtering the catalog, changing stock and discontinuing products. It has no HTTP or JSON concepts. It also needs nothing from outside: the data lives in memory, so the domain has **no ports of its own**. If the inventory had to be saved to a file or a database, that would be its first port (for example a `ProductRepository` interface owned by the domain).

### API (HTTP contract): `infrastructure`

| Classes | Role |
|---|---|
| `EndpointContext`, `EndpointOperator` | **Ports.** The interfaces this layer needs: read a request and write a response, run an operation. |
| `JsonHandler` | Concrete JSON helper backed by Gson. It is not a port: swapping JSON libraries was not worth an interface in this kata. |
| `EndpointHandler` | Runs any operator in the same way. It parses the body into the expected DTO, serializes the result, turns errors into status codes (`400` invalid input, `404` missing resource, `500` unexpected error) and logs every request with `java.util.logging` (`INFO` success, `WARNING` client error, `SEVERE` internal error). |
| `adapters/operators/*Operator` | One per route. Each reads its path or query parameters, validates them, and calls the domain. |
| `HttpStatus`, `ApiException`, `dtos/*` | The vocabulary of the contract: status codes, errors and request/response shapes. |

This layer knows HTTP, but not *which* framework is used. The operators receive the domain operation as a function (`inventory::stocksOf`, `inventory::discontinue`, …). Those function types act as the input ports of the domain: each operator depends on exactly the operation it needs, not on the whole `Inventory` class.

### Technology adapters: `infrastructure/adapters` and `WarehouseServer`

| Class | Implements |
|---|---|
| `JavalinEndpointContext` | `EndpointContext` on top of Javalin's `Context` |
| `WarehouseServer` | Composition: creates the `Inventory`, registers the Javalin routes, and connects each route to its operator and domain function |

These are the only classes that import Javalin (`JavalinEndpointContext`, `WarehouseServer`). Gson is only imported by `JsonHandler`.

### What this buys

- **Replaceable libraries.** Switching from Javalin to another framework means a new `EndpointContext` adapter and new route wiring. Switching Gson for another JSON library means rewriting `JsonHandler` only. The domain and the operators don't change.
- **Testable without a server.** The tests implement `EndpointContext` with a fake, so they check every status code without starting Javalin.
- **A clear place for each change.** A new warehouse rule goes in the domain. A new route or status code goes in the API layer. A new library goes in the adapters.

## HTTP contract

Base URL: `http://localhost:5001/warehouse`. Every response with a body is `application/json`.

Errors always use the same shape:

```json
{ "message": "This product is not sold. Make sure to write the product name, brand an category correctly", "error": "NOT_FOUND" }
```

| Method | Route | Input | Success | Errors |
|---|---|---|---|---|
| `GET` | `/catalog` | optional query `?all=true` | `200` + `{ "products": [...] }` | — |
| `GET` | `/catalog/{category}` | category in UPPER_CASE, e.g. `BOOKS` | `200` + `{ "products": [...] }` | `404` unknown category |
| `GET` | `/stocks/{name}/{brand}/{category}` | path params | `200` + `{ "product": {...}, "stocks": n }` | `404` product not sold or unknown category |
| `PUT` | `/catalog/update` | body `{ "products": [Product, ...] }` | `200`, empty body | `400` invalid JSON or missing body |
| `PUT` | `/products/update` | body `{ "product": Product, "stock": n }` | `200`, empty body | `400` negative stock or invalid body, `404` product not in the warehouse |
| `DELETE` | `/products/delete/{name}/{brand}/{category}` | path params | `200`, empty body | `404` product not in the warehouse |

Any unexpected error returns `500`.

### Reproducible examples

The examples use `curl` from Git Bash (on PowerShell, use `curl.exe`). Run them in order on a freshly started server.

**1. Fill the catalog (2 × Clean Code, 1 × Chess Gambit)**

```bash
curl -i -X PUT http://localhost:5001/warehouse/catalog/update \
  -d '{"products":[
        {"name":"Clean Code","type":"BOOKS","brand":"Prentice Hall"},
        {"name":"Clean Code","type":"BOOKS","brand":"Prentice Hall"},
        {"name":"Chess Gambit","type":"BOOKS","brand":"Opening Moves"}]}'
```
```
HTTP/1.1 200 OK
```

**2. List the catalog**

```bash
curl http://localhost:5001/warehouse/catalog
```
```json
{
  "products": [
    { "name": "Clean Code", "type": "BOOKS", "brand": "Prentice Hall" },
    { "name": "Chess Gambit", "type": "BOOKS", "brand": "Opening Moves" }
  ]
}
```
The order of the products is not guaranteed.

**3. Products of a category**

```bash
curl http://localhost:5001/warehouse/catalog/BOOKS
```
Returns `200` with the same two products. `.../catalog/NOPE` returns `404`.

**4. Stock of a product**

```bash
curl "http://localhost:5001/warehouse/stocks/Clean%20Code/Prentice%20Hall/BOOKS"
```
```json
{
  "product": { "name": "Clean Code", "type": "BOOKS", "brand": "Prentice Hall" },
  "stocks": 2
}
```

**5. Change the stock of a product**

```bash
curl -i -X PUT http://localhost:5001/warehouse/products/update \
  -d '{"product":{"name":"Clean Code","type":"BOOKS","brand":"Prentice Hall"},"stock":10}'
```
```
HTTP/1.1 200 OK
```
Step 4 now returns `"stocks": 10`.

**6. Discontinue a product**

```bash
curl -i -X DELETE "http://localhost:5001/warehouse/products/delete/Chess%20Gambit/Opening%20Moves/BOOKS"
```
```
HTTP/1.1 200 OK
```
The product no longer appears in the catalog. Repeating the request returns `404`.

### Invalid requests

| Request | Response |
|---|---|
| `GET /stocks/Unknown/Nobody/BOOKS` | `404 NOT_FOUND` |
| `PUT /products/update` with `"stock": -1` | `400 BAD_REQUEST` |
| `PUT /products/update` for a product that isn't in the warehouse | `404 NOT_FOUND` |
| `PUT /catalog/update` with body `{oops` | `400 BAD_REQUEST`: `Request body is not valid JSON` |
| `PUT /catalog/update` with no body | `400 BAD_REQUEST`: `Request body is required` |
| `DELETE` a product twice | second time `404 NOT_FOUND` |

```bash
curl -i -X PUT http://localhost:5001/warehouse/products/update \
  -d '{"product":{"name":"Clean Code","type":"BOOKS","brand":"Prentice Hall"},"stock":-1}'
```
```
HTTP/1.1 400 Bad Request
Content-Type: application/json

{
  "message": "Cannot update product\u0027s stocks with a stock quantity less than zero",
  "error": "BAD_REQUEST"
}
```

## Web page

`src/main/resources/web/index.html` is a small page served by the same server at `http://localhost:5001/`. It uses only the endpoints above. Every action shows its route, request body, status code and JSON response, so the API can be demonstrated without curl. **Load sample inventory** fills the warehouse through `PUT /catalog/update`.

## Verification

**Automated tests** (`mvn test`, 25 tests, none start the server):

- `InventoryTest`: the domain rules: stock counting, catalog with and without zero-stock products, category filter, stock updates (including negative amounts and unknown products), and discontinuing.
- `EndpointHandlerTest`: every operator through `EndpointHandler` with a fake `EndpointContext`. It checks the status code of each valid and invalid case (200, 400, 404, 500) and that error bodies contain `error` and `message`.

**Manual verification:** the curl examples above, run against a live server, checking both the status code and the JSON body.

## Versions

| Tag | Description |
|---|---|
| `v1.0.0` | First version: full HTTP contract, three-layer architecture, request logging, web page and 25 tests. |

Check out a version with `git checkout v1.0.0`.

## Repetitions of the kata

> TODO: describe how the kata was repeated (branches/commits for each repetition) and the small variation introduced in each one.

## Video

> TODO: link to the explanatory video (max. 7 minutes).
