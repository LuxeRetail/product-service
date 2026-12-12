package com.luxeretail.shared.infrastructure.migration;

import java.util.Map;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;

public final class V002AddCategory_20261212_112614 implements DynamoMigration {
    @Override
    public void apply(DynamoDbClient client, String categoryTable) {
        var scan = ScanRequest.builder().tableName(categoryTable)
                .projectionExpression("category_id")
                .filterExpression("attribute_not_exists(created_by_employee_id)")
                .consistentRead(true).build();
        for (var page : client.scanPaginator(scan)) {
            for (var item : page.items()) {
                try {
                    client.updateItem(request -> request.tableName(categoryTable)
                            .key(Map.of("category_id", item.get("category_id")))
                            .conditionExpression("attribute_exists(category_id) AND attribute_not_exists(created_by_employee_id)")
                            .updateExpression("SET created_by_employee_id = :unknown")
                            .expressionAttributeValues(Map.of(":unknown", AttributeValue.builder().nul(true).build())));
                } catch (ConditionalCheckFailedException concurrentChange) {
                    // Preserve a concurrently recorded creator or a deleted category.
                }
            }
        }
    }
}
