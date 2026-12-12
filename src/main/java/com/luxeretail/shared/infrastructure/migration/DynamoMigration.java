package com.luxeretail.shared.infrastructure.migration;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

public interface DynamoMigration {
    void apply(DynamoDbClient client, String categoryTable);
}
