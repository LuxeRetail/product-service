product-service

## Java DynamoDB migrations

Migration classes live in `src/main/java/com/luxeretail/shared/infrastructure/migration`. Each implements `DynamoMigration`.
Run these commands from product-service in Git Bash, Linux, or macOS with Java 17 and Maven on PATH.
The database must already be running. The script builds the current Java code before each command.

```sh
sh scripts/migration-status.sh
sh scripts/add-migration.sh
# Enter a PascalCase name when prompted, such as AddCategoryIndex.
# Edit the generated Java class to define the database change.
sh scripts/apply-migrations.sh
sh scripts/migration-status.sh
```

The add-migration command generates a numbered Java template. Implement its apply method using the AWS SDK.
It does not infer changes from domain classes. Apply runs pending migrations and records their results.
Status reads the migration history without writing to the database.

The CLI defaults to DynamoDB Local at http://localhost:8000. Set DYNAMODB_LOCAL_ENDPOINT,
AWS_REGION and CATEGORY_TABLE_NAME to override the target. An empty endpoint uses AWS credential
resolution and the regional DynamoDB service. Check the target before applying.

The CLI discovers compiled V001Name-style classes, orders them by version, and rejects duplicate versions.
New templates deliberately fail until implemented. The service starts normally unless --migrate is provided.
History lives in product_schema_migrations with version, class name, compiled checksum, status, attempt ID,
and timestamps. Applied versions are skipped. Applied changes require a new migration.
Keep the Java compiler version consistent because checksums are based on the compiled migration class.
The original applied shell version 001 is recognized by its exact recorded checksum and retained.

Migrations must be safe to retry after a partial failure. FAILED entries can be retried.
A RUNNING entry after an interrupted process requires operator inspection before changing its state.

From infrastructure-service, the equivalent explicit Docker commands are:

```powershell
docker compose build product-migrations
docker compose run --rm --no-deps product-migrations status
docker compose run --rm --no-deps product-migrations up
```

Generated migration names include the current local date and time, for example V002AddCategoryIndex_20261212_104500.java. Version numbers determine execution order.


## Choose your terminal

The migration runner is Java. Use the launcher matching your terminal.

| Terminal | Add a migration | Apply pending | Check history |
| --- | --- | --- | --- |
| PowerShell | `./scripts/add-migration.ps1` | `./scripts/apply-migrations.ps1` | `./scripts/migration-status.ps1` |
| Windows Command Prompt | `scripts\add-migration.cmd` | `scripts\apply-migrations.cmd` | `scripts\migration-status.cmd` |
| Bash, zsh or POSIX shell | `sh scripts/add-migration.sh` | `sh scripts/apply-migrations.sh` | `sh scripts/migration-status.sh` |

All launchers require Java 17 and Maven on PATH. Add-migration prompts for a name, or accepts it as the first argument.
When already inside scripts, use `./add-migration.ps1` in PowerShell.


## Category creator tracking

CreateCategory requires a nonblank employeeId in the JSON request. It is currently supplied by the caller
and is unverified. Replace this input with the authenticated employee identity when authentication is implemented.
The category stores created_by_employee_id. Migration 002 marks historical creators as DynamoDB NULL,
meaning unknown, and preserves any existing creator. It is safe to retry and handles paginated tables.
Creation and update timestamps on existing categories remain intact.


## Category and product use cases

Use [product-service.http](../api-gateway/api-client/http/product-service.http) with the VS Code REST Client extension.
Its default address is `http://localhost:8080`, through api-gateway.
The direct product-service Compose port remains `http://localhost:8083`; when using it,
change the health request path to `/actuator/health`.
Run the named create requests before the requests that reference their IDs. The SKU is generated
by Add draft variant and reused from that request. Retirement examples come last.

| Feature | Method and path | Purpose |
| --- | --- | --- |
| Category | POST `/api/products/categories` | Create a draft, with employeeId |
| Category | GET `/api/products/categories/{id}` | Read details and creator |
| Category | PUT `/api/products/categories/{id}` | Replace name and slug |
| Category | PUT `/api/products/categories/{id}/parent` | Move, with ancestor cycle protection; null makes a root |
| Category | PUT `/api/products/categories/{id}/status` | Activate, deactivate, reactivate or archive |
| Category | GET `/api/products/categories` | Browse; optional parentCategoryId (`root` for roots), status, limit, cursor |
| Category | GET `/api/products/categories/{id}/breadcrumb` | Resolve the root-to-category path |
| Product | POST `/api/products` | Create a draft in an existing, nonarchived category, with employeeId |
| Product | GET `/api/products/{id}` | Read product, variants and creator |
| Product | PUT `/api/products/{id}` | Replace descriptive fields and category assignment |
| Product | POST `/api/products/{id}/variants` | Add a draft variant with a globally unique SKU |
| Product | PUT `/api/products/{id}/variants/{sku}` | Replace name, options and optional weight |
| Product | PUT `/api/products/{id}/variants/{sku}/price` | Set integer minor units and ISO currency |
| Product | PUT `/api/products/{id}/variants/{sku}/status` | Activate, deactivate or retire a variant |
| Product | PUT `/api/products/{id}/status` | Publish, deactivate, reactivate or archive |
| Product | GET `/api/products` | Storefront browsing; categoryId, limit and cursor supported |
| Product | GET `/api/products?storefront=false` | Staff browsing, including drafts; optional status filter |
| Product | GET `/api/products/variants/{sku}` | Resolve a sellable SKU and current catalog price for checkout |

PUT requests replace the fields shown in the API client. They are not partial PATCH requests.
Lifecycle: DRAFT -> ACTIVE or ARCHIVED; ACTIVE -> INACTIVE or ARCHIVED;
INACTIVE -> ACTIVE or ARCHIVED. ARCHIVED is terminal. Repeating the same status is a no-op.
Archive replaces physical deletion, preserving references held by other services.

A product requires an active variant and active category ancestry to publish. A published product
cannot lose its final active variant. Deactivate the product before retiring that variant.
Deactivating a category hides its products from storefront browsing and sellable SKU lookup;
it does not rewrite every descendant or product. Category selection is an exact category match,
not an automatic subtree search. Category breadcrumb resolves ancestry separately.

Creators and creation times remain unchanged by edits. employeeId is caller supplied and unverified;
existing unknown creators remain unknown. Authentication and staff authorization are future work.
Catalog price is not a stock check or a guaranteed order price: Order must validate and snapshot its price,
and Inventory owns stock and reservations.

Domain objects enforce local invariants without Spring or AWS dependencies. Application services use
inbound contracts and outbound repositories; feature infrastructure implements those contracts.
Product variants belong to the Product aggregate. Product infrastructure bridges category availability
through its CategoryCatalog outbound contract. The shared package holds lifecycle, technical errors,
pagination, the DynamoDB client and migration infrastructure.

Writes use optimistic updated_at conditions; product/variant writes are a DynamoDB transaction,
including global SKU ownership checks. Conflicting writes return 409; reload and retry deliberately.
This transaction design caps a product at 98 variants; DynamoDB item and transaction byte limits still apply.
Category moves condition-check their ancestor versions. Category availability checks and product writes
are separate aggregate operations, so sellability is checked again when browsing or resolving a SKU.

Browsing currently uses bounded, filtered DynamoDB scans and per-product aggregate reads. Always follow
nextCursor until null, even when an intermediate page is empty. limit bounds scanned items, not the
number of matching results. This is a functional baseline; high-volume search needs access-pattern
indexes or a search projection. Slugs are descriptive and are not globally unique identifiers.

Migration V003CreateProductCatalog creates `products` (product_id partition key) and
`product_variants` (sku partition key). Existing category records are preserved. Product headers retain
variant_skus so aggregate reads avoid scanning all variants. Table names can be overridden with
PRODUCT_TABLE_NAME and VARIANT_TABLE_NAME; CATEGORY_TABLE_NAME remains supported.
Apply migrations explicitly before using the APIs; startup does not mutate schema.

From infrastructure-service in PowerShell:

```powershell
docker compose up -d product-db
docker compose build product-migrations
docker compose run --rm --no-deps product-migrations up
docker compose run --rm --no-deps product-migrations status
docker compose up -d --build product-service
```

The persistent DynamoDB volume survives container restarts. Do not use `down -v` when retaining data.
For domain regression tests, run `mvn test` from product-service with Java 17 and Maven.


## Access through the gateway

With this service running, start the gateway from infrastructure-service:

```powershell
docker compose up -d --build --no-deps api-gateway
```

Use http://localhost:8080 for the same `/api/products` and `/api/products/**` URLs.
GET `/health/product-service` checks the upstream through the gateway.


## Request validation

The HTTP layer uses Jakarta Bean Validation (`spring-boot-starter-validation`). Every request body
is annotated with `@Valid`. Required names, slugs, IDs and creator fields use `@NotBlank`;
prices require nonnull, nonnegative minor units and a three-letter uppercase currency code.
Optional weight must be nonnegative; option-map keys and values must be nonblank.
Optional parent IDs and variant names can be omitted but cannot be blank when supplied.
Lifecycle status must be DRAFT, ACTIVE, INACTIVE or ARCHIVED, and browse limits are 1 through 100.

Invalid bodies and parameters return HTTP 400 ProblemDetail responses. Constraint failures include
an `errors` array of field names and messages; malformed or missing JSON returns a clear 400 detail.
Supported currency codes and valid lifecycle transitions remain checked by domain/application rules.
Validation annotations stay in the presentation layer; domain invariants also protect non-HTTP callers.
No database migration is needed for these boundary checks. Validation examples are in the .http client.

## Cross-service references

Creating a category/product requires an existing ACTIVE User employee. Configure `USER_SERVICE_URL`
and `USER_SERVICE_TOKEN` for standalone runs, or use the infrastructure launcher. Unknown employees
return 404, inactive employees 409, and failed User communication/authentication 503 without a catalog write.
`GET /api/products/variants/{sku}/catalog` returns existing identity/status for Inventory, including drafts;
`GET /api/products/variants/{sku}` remains the stricter sellable contract.
