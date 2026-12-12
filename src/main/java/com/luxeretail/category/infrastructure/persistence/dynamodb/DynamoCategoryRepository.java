package com.luxeretail.category.infrastructure.persistence.dynamodb;

import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.domain.CatalogStatus;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.time.Instant;
import java.util.Optional;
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
    public Optional<Category> findById(CategoryId id) {
        var item = client.getItem(request -> request.tableName(tableName)
                .key(Map.of(CATEGORY_ID, AttributeValue.fromS(id.value())))
                .consistentRead(true)).item();
        if (item.isEmpty()) {
            return Optional.empty();
        }
        String parentId = optionalText(item, "parent_category_id");
        String creatorId = optionalText(item, "created_by_employee_id");
        return Optional.of(new Category(id, parentId == null ? null : new CategoryId(parentId),
                item.get("name").s(), item.get("slug").s(), CatalogStatus.valueOf(item.get("status").s()),
                Instant.parse(item.get("created_at").s()), Instant.parse(item.get("updated_at").s()),
                creatorId == null ? null : new EmployeeId(creatorId)));
    }

    private static String optionalText(Map<String, AttributeValue> item, String key) {
        return Optional.ofNullable(item.get(key)).map(AttributeValue::s).orElse(null);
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
    public void move(Category category, java.util.List<Category> ancestors, Instant expectedUpdatedAt) {
        var writes = new java.util.ArrayList<software.amazon.awssdk.services.dynamodb.model.TransactWriteItem>();
        writes.add(software.amazon.awssdk.services.dynamodb.model.TransactWriteItem.builder().put(put ->
                put.tableName(tableName).item(toItem(category))
                        .conditionExpression("updated_at = :expected")
                        .expressionAttributeValues(Map.of(":expected", AttributeValue.fromS(expectedUpdatedAt.toString())))).build());
        for (var ancestor : ancestors) {
            writes.add(software.amazon.awssdk.services.dynamodb.model.TransactWriteItem.builder().conditionCheck(check ->
                    check.tableName(tableName).key(Map.of(CATEGORY_ID, AttributeValue.fromS(ancestor.categoryId().value())))
                            .conditionExpression("updated_at = :expected")
                            .expressionAttributeValues(Map.of(":expected", AttributeValue.fromS(ancestor.updatedAt().toString())))).build());
        }
        try {
            client.transactWriteItems(request -> request.transactItems(writes));
        } catch (software.amazon.awssdk.services.dynamodb.model.TransactionCanceledException error) {
            throw new com.luxeretail.shared.application.ConcurrentCatalogChangeException(error);
        }
    }

    @Override
    public void update(Category category, Instant expectedUpdatedAt) {
        try {
            client.putItem(request -> request.tableName(tableName).item(toItem(category))
                    .conditionExpression("attribute_exists(category_id) AND updated_at = :expected")
                    .expressionAttributeValues(Map.of(":expected", AttributeValue.fromS(expectedUpdatedAt.toString()))));
        } catch (ConditionalCheckFailedException error) {
            throw new com.luxeretail.shared.application.ConcurrentCatalogChangeException(error);
        }
    }

    @Override
    public void add(Category category) {
        try {
            client.putItem(request -> request.tableName(tableName).item(toItem(category))
                    .conditionExpression("attribute_not_exists(#id)")
                    .expressionAttributeNames(Map.of("#id", CATEGORY_ID)));
        } catch (ConditionalCheckFailedException exception) {
            throw new IllegalStateException("Category ID already exists", exception);
        }
    }

    private Map<String, AttributeValue> toItem(Category category) {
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
        return item;
    }
}
