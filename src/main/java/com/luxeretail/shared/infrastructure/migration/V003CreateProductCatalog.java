package com.luxeretail.shared.infrastructure.migration;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
public final class V003CreateProductCatalog implements DynamoMigration {
    public void apply(DynamoDbClient client, String categoryTable) {
        V001CreateCategories.ensureTable(client, System.getenv().getOrDefault("PRODUCT_TABLE_NAME", "products"), "product_id");
        V001CreateCategories.ensureTable(client, System.getenv().getOrDefault("VARIANT_TABLE_NAME", "product_variants"), "sku");
    }
}
