package com.luxeretail.shared.infrastructure.migration;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

public final class V001CreateCategories implements DynamoMigration {
    @Override
    public void apply(DynamoDbClient client, String categoryTable) {
        ensureTable(client, categoryTable, "category_id");
    }

    static void ensureTable(DynamoDbClient client, String table, String key) {
        try {
            client.describeTable(request -> request.tableName(table));
        } catch (ResourceNotFoundException missing) {
            try {
                client.createTable(request -> request.tableName(table)
                        .attributeDefinitions(attribute -> attribute.attributeName(key).attributeType(ScalarAttributeType.S))
                        .keySchema(attribute -> attribute.attributeName(key).keyType(KeyType.HASH))
                        .billingMode(BillingMode.PAY_PER_REQUEST));
            } catch (ResourceInUseException concurrentCreation) {
                // Another migration process created the same table.
            }
        }
        try (var waiter = client.waiter()) {
            waiter.waitUntilTableExists(request -> request.tableName(table)).matched().response()
                    .orElseThrow(() -> new IllegalStateException("Table did not become active: " + table));
        }
        var description = client.describeTable(request -> request.tableName(table)).table();
        if (description.keySchema().size() != 1
                || !key.equals(description.keySchema().get(0).attributeName())
                || description.keySchema().get(0).keyType() != KeyType.HASH
                || description.attributeDefinitions().stream().noneMatch(
                        attribute -> key.equals(attribute.attributeName()) && attribute.attributeType() == ScalarAttributeType.S)) {
            throw new IllegalStateException("Unexpected key schema for " + table);
        }
    }
}
