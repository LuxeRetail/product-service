package com.luxeretail.shared.infrastructure.migration;

import java.util.Map;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.KeyType;

/** Baseline only compatible tables; never recreate or rewrite catalog records. */
public final class V004ValidateCatalogKeys implements DynamoMigration {
    public void apply(DynamoDbClient client, String categoryTable) {
        var tables = Map.of(categoryTable, "category_id",
                System.getenv().getOrDefault("PRODUCT_TABLE_NAME", "products"), "product_id",
                System.getenv().getOrDefault("VARIANT_TABLE_NAME", "product_variants"), "sku");
        tables.forEach((name, key) -> {
            var table = client.describeTable(request -> request.tableName(name)).table();
            if (table.keySchema().size() != 1 || !table.keySchema().get(0).attributeName().equals(key)
                    || table.keySchema().get(0).keyType() != KeyType.HASH
                    || table.attributeDefinitions().stream().noneMatch(attribute ->
                        attribute.attributeName().equals(key) && "S".equals(attribute.attributeTypeAsString()))) {
                throw new IllegalStateException("Incompatible catalog table schema: " + name);
            }
        });
    }
}
