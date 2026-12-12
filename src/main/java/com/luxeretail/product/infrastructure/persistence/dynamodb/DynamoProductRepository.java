package com.luxeretail.product.infrastructure.persistence.dynamodb;
import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.Product;
import java.util.*;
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
