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
                item.get("slug").s(), optional(item, "description"), optional(item, "brand"),
                CatalogStatus.valueOf(item.get("status").s()), Instant.parse(item.get("created_at").s()),
                Instant.parse(item.get("updated_at").s()), variants, creator == null ? null : new EmployeeId(creator)));
    }

    private ProductVariant fromVariant(Map<String, AttributeValue> item) {
        var options = new HashMap<String, String>();
        Optional.ofNullable(item.get("option_values")).map(AttributeValue::m).orElseGet(Map::of)
                .forEach((key, value) -> options.put(key, value.s()));
        String weight = Optional.ofNullable(item.get("weight_grams")).map(AttributeValue::n).orElse(null);
        return new ProductVariant(new Sku(item.get("sku").s()), new ProductId(item.get("product_id").s()),
                optional(item, "variant_name"), options,
                new Money(Long.parseLong(item.get("unit_price_minor").n()), Currency.getInstance(item.get("currency").s())),
                weight == null ? null : Integer.valueOf(weight), CatalogStatus.valueOf(item.get("status").s()),
                Instant.parse(item.get("updated_at").s()));
    }

    private static String optional(Map<String, AttributeValue> item, String key) {
        return Optional.ofNullable(item.get(key)).map(AttributeValue::s).orElse(null);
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
        if (!product.variants().isEmpty()) { item.put("variant_skus", AttributeValue.builder().ss(product.variants().keySet().stream().map(sku -> sku.value()).toList()).build()); }
        return item;
    }
    private static AttributeValue text(String value) { return AttributeValue.fromS(value); }
}
