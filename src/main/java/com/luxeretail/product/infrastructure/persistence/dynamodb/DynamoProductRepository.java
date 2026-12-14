package com.luxeretail.product.infrastructure.persistence.dynamodb;
import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.Product;
import java.util.*;
import java.time.Instant;
import com.luxeretail.product.domain.ProductVariant;
import com.luxeretail.product.domain.valueobject.*;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.domain.CatalogStatus;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
public final class DynamoProductRepository implements ProductRepository {
    private final DynamoDbClient client;
    private final String productsTable;
    private final String variantsTable;
    public DynamoProductRepository(DynamoDbClient client, String productsTable, String variantsTable) {
        this.client = client;
        this.productsTable = productsTable;
        this.variantsTable = variantsTable;
    }


    public com.luxeretail.shared.application.Page<Product> list(String categoryId, String status, int limit, String cursor) {
        var request = ScanRequest.builder().tableName(productsTable).consistentRead(true).limit(limit);
        var filters = new ArrayList<String>();
        var values = new HashMap<String, AttributeValue>();
        var names = new HashMap<String, String>();
        if (categoryId != null) {
            filters.add("category_id = :category");
            values.put(":category", text(categoryId));
        }
        if (status != null) {
            filters.add("#status = :status");
            names.put("#status", "status");
            values.put(":status", text(status));
        }
        if (!filters.isEmpty()) { request.filterExpression(String.join(" AND ", filters)); }
        if (!values.isEmpty()) { request.expressionAttributeValues(values); }
        if (!names.isEmpty()) { request.expressionAttributeNames(names); }
        if (cursor != null) { request.exclusiveStartKey(Map.of("product_id", text(cursor))); }
        var result = client.scan(request.build());
        var products = result.items().stream().map(item -> findById(new ProductId(item.get("product_id").s())))
                .flatMap(Optional::stream).toList();
        String next = result.hasLastEvaluatedKey() ? result.lastEvaluatedKey().get("product_id").s() : null;
        return new com.luxeretail.shared.application.Page<>(products, next);
    }


    public Optional<Product> findBySku(Sku sku) {
        var item = client.getItem(request -> request.tableName(variantsTable).key(Map.of("sku", text(sku.value()))).consistentRead(true)).item();
        return item.isEmpty() ? Optional.empty() : findById(new ProductId(item.get("product_id").s()));
    }

    public Optional<Product> findById(ProductId id) {
        var item = client.getItem(request -> request.tableName(productsTable)
                .key(Map.of("product_id", text(id.value()))).consistentRead(true)).item();
        if (item.isEmpty()) { return Optional.empty(); }
        var variants = new HashMap<Sku, ProductVariant>();
        for (var sku : Optional.ofNullable(item.get("variant_skus")).map(AttributeValue::ss).orElseGet(List::of)) {
            var row = client.getItem(request -> request.tableName(variantsTable).key(Map.of("sku", text(sku))).consistentRead(true)).item();
            if (row.isEmpty()) { throw new IllegalStateException("Product contains a missing variant"); }
            var variant = fromVariant(row);
            variants.put(variant.sku(), variant);
        }
        var current = client.getItem(request -> request.tableName(productsTable)
                .key(Map.of("product_id", text(id.value()))).consistentRead(true)).item();
        if (!Objects.equals(current.get("updated_at"), item.get("updated_at"))) {
            throw new com.luxeretail.shared.application.ConcurrentCatalogChangeException(null);
        }
        String creator = optional(item, "created_by_employee_id");
        return Optional.of(new Product(id, new CategoryId(item.get("category_id").s()), item.get("name").s(),
                item.get("slug").s(), optional(item, "description"), optional(item, "brand"), optional(item, "image_url"),
                CatalogStatus.valueOf(item.get("status").s()), Instant.parse(item.get("created_at").s()),
                Instant.parse(item.get("updated_at").s()), variants, creator == null ? null : new EmployeeId(creator)));
    }

    private ProductVariant fromVariant(Map<String, AttributeValue> item) {
        var options = new HashMap<String, String>();
        Optional.ofNullable(item.get("option_values")).map(AttributeValue::m).orElseGet(Map::of)
                .forEach((key, value) -> options.put(key, value.s()));
        return new ProductVariant(new Sku(item.get("sku").s()), new ProductId(item.get("product_id").s()),
                optional(item, "variant_name"), options,
                new Money(Long.parseLong(item.get("unit_price_minor").n()), Currency.getInstance(item.get("currency").s())),
                CatalogStatus.valueOf(item.get("status").s()),
                Instant.parse(item.get("updated_at").s()));
    }

    private static String optional(Map<String, AttributeValue> item, String key) {
        return Optional.ofNullable(item.get(key)).map(AttributeValue::s).orElse(null);
    }


    public void save(Product product, Instant expectedUpdatedAt) {
        if (product.variants().size() > 98) { throw new IllegalStateException("A product supports at most 98 variants"); }
        var writes = new ArrayList<TransactWriteItem>();
        writes.add(TransactWriteItem.builder().put(put -> put.tableName(productsTable).item(toItem(product))
                .conditionExpression("attribute_exists(product_id) AND updated_at = :expected")
                .expressionAttributeValues(Map.of(":expected", text(expectedUpdatedAt.toString())))).build());
        for (var variant : product.variants().values()) {
            writes.add(TransactWriteItem.builder().put(put -> put.tableName(variantsTable).item(toItem(variant))
                    .conditionExpression("attribute_not_exists(sku) OR product_id = :owner")
                    .expressionAttributeValues(Map.of(":owner", text(product.productId().value())))).build());
        }
        try {
            client.transactWriteItems(request -> request.transactItems(writes));
        } catch (TransactionCanceledException error) {
            if (error.cancellationReasons().isEmpty() || error.cancellationReasons().stream().anyMatch(reason ->
                    !java.util.Set.of("None", "ConditionalCheckFailed", "TransactionConflict").contains(reason.code()))) { throw error; }
            throw new com.luxeretail.shared.application.ConcurrentCatalogChangeException(error);
        }
    }

    private Map<String, AttributeValue> toItem(ProductVariant variant) {
        var item = new HashMap<String, AttributeValue>();
        item.put("sku", text(variant.sku().value()));
        item.put("product_id", text(variant.productId().value()));
        item.put("unit_price_minor", AttributeValue.fromN(Long.toString(variant.unitPrice().minorUnits())));
        item.put("currency", text(variant.unitPrice().currency().getCurrencyCode()));
        item.put("status", text(variant.status().name()));
        item.put("updated_at", text(variant.updatedAt().toString()));
        var options = new HashMap<String, AttributeValue>();
        variant.optionValues().forEach((key, value) -> options.put(key, text(value)));
        item.put("option_values", AttributeValue.builder().m(options).build());
        if (variant.variantName() != null) { item.put("variant_name", text(variant.variantName())); }
        return item;
    }

    public boolean existsInCategory(String categoryId) {
        return client.scanPaginator(request -> request.tableName(productsTable).consistentRead(true)
                .filterExpression("category_id = :category")
                .expressionAttributeValues(Map.of(":category", text(categoryId)))).items().stream().findAny().isPresent();
    }

    public void delete(Product product) {
        var writes = new ArrayList<TransactWriteItem>();
        writes.add(TransactWriteItem.builder().delete(delete -> delete.tableName(productsTable)
                .key(Map.of("product_id", text(product.productId().value())))
                .conditionExpression("updated_at = :expected")
                .expressionAttributeValues(Map.of(":expected", text(product.updatedAt().toString())))).build());
        for (var sku : product.variants().keySet()) {
            writes.add(TransactWriteItem.builder().delete(delete -> delete.tableName(variantsTable)
                    .key(Map.of("sku", text(sku.value())))).build());
        }
        transact(writes);
    }

    public void deleteVariant(Product remaining, Sku sku, Instant expectedUpdatedAt) {
        transact(List.of(
                TransactWriteItem.builder().put(put -> put.tableName(productsTable).item(toItem(remaining))
                        .conditionExpression("updated_at = :expected")
                        .expressionAttributeValues(Map.of(":expected", text(expectedUpdatedAt.toString())))).build(),
                TransactWriteItem.builder().delete(delete -> delete.tableName(variantsTable)
                        .key(Map.of("sku", text(sku.value())))).build()));
    }

    private void transact(List<TransactWriteItem> writes) {
        try {
            client.transactWriteItems(request -> request.transactItems(writes));
        } catch (TransactionCanceledException error) {
            if (error.cancellationReasons().isEmpty() || error.cancellationReasons().stream().anyMatch(reason ->
                    !java.util.Set.of("None", "ConditionalCheckFailed", "TransactionConflict").contains(reason.code()))) { throw error; }
            throw new com.luxeretail.shared.application.ConcurrentCatalogChangeException(error);
        }
    }

    public void add(Product product) {
        try {
            client.putItem(request -> request.tableName(productsTable).item(toItem(product))
                    .conditionExpression("attribute_not_exists(product_id)"));
        } catch (ConditionalCheckFailedException error) {
            throw new com.luxeretail.shared.application.ConcurrentCatalogChangeException(error);
        }
    }
    private Map<String, AttributeValue> toItem(Product product) {
        var item = new HashMap<String, AttributeValue>();
        item.put("product_id", text(product.productId().value()));
        item.put("category_id", text(product.categoryId().value()));
        item.put("name", text(product.name()));
        item.put("slug", text(product.slug()));
        item.put("status", text(product.status().name()));
        item.put("created_at", text(product.createdAt().toString()));
        item.put("updated_at", text(product.updatedAt().toString()));
        item.put("created_by_employee_id", product.createdByEmployeeId() == null ? AttributeValue.builder().nul(true).build() : text(product.createdByEmployeeId().value()));
        if (product.description() != null) { item.put("description", text(product.description())); }
        if (product.brand() != null) { item.put("brand", text(product.brand())); }
        if (product.imageUrl() != null) { item.put("image_url", text(product.imageUrl())); }
        if (!product.variants().isEmpty()) { item.put("variant_skus", AttributeValue.builder().ss(product.variants().keySet().stream().map(sku -> sku.value()).toList()).build()); }
        return item;
    }
    private static AttributeValue text(String value) { return AttributeValue.fromS(value); }
}
