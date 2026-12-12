package com.luxeretail.category.infrastructure.persistence.dynamodb;

import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;
import java.util.HashMap;
import java.util.Map;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

public final class DynamoCategoryRepository implements CategoryRepository {
    private static final String CATEGORY_ID = "category_id";
    private final DynamoDbClient client;
    private final String tableName;

    public DynamoCategoryRepository(DynamoDbClient client, String tableName) {
        this.client = client;
        this.tableName = tableName;
    }

    @Override
    public boolean existsById(CategoryId id) {
        var result = client.getItem(request -> request.tableName(tableName)
                .key(Map.of(CATEGORY_ID, AttributeValue.fromS(id.value())))
                .projectionExpression("#id")
                .expressionAttributeNames(Map.of("#id", CATEGORY_ID))
                .consistentRead(true));
        return !result.item().isEmpty();
    }

    @Override
    public void add(Category category) {
        var item = new HashMap<String, AttributeValue>();
        item.put(CATEGORY_ID, AttributeValue.fromS(category.categoryId().value()));
        item.put("name", AttributeValue.fromS(category.name()));
        item.put("slug", AttributeValue.fromS(category.slug()));
        item.put("status", AttributeValue.fromS(category.status().name()));
        item.put("created_by_employee_id", category.createdByEmployeeId() == null
                ? AttributeValue.builder().nul(true).build()
                : AttributeValue.fromS(category.createdByEmployeeId().value()));
        if (category.parentCategoryId() != null) {
            item.put("parent_category_id", AttributeValue.fromS(category.parentCategoryId().value()));
        }
        item.put("created_at", AttributeValue.fromS(category.createdAt().toString()));
        item.put("updated_at", AttributeValue.fromS(category.updatedAt().toString()));
        try {
            client.putItem(request -> request.tableName(tableName).item(item)
                    .conditionExpression("attribute_not_exists(#id)")
                    .expressionAttributeNames(Map.of("#id", CATEGORY_ID)));
        } catch (ConditionalCheckFailedException exception) {
            throw new IllegalStateException("Category ID already exists", exception);
        }
    }
}
