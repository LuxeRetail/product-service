package com.luxeretail.shared.infrastructure.migration;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

public final class V002AddCategory_20261212_112614 implements DynamoMigration {
    @Override
    public void apply(DynamoDbClient client, String categoryTable) {
        throw new UnsupportedOperationException("Implement this migration");
    }
}
