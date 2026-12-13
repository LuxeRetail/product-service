package com.luxeretail.shared.infrastructure.client;

import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.category.infrastructure.persistence.dynamodb.DynamoCategoryRepository;
import com.luxeretail.product.domain.Product;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.product.infrastructure.persistence.dynamodb.DynamoProductRepository;
import com.luxeretail.shared.application.ConcurrentCatalogChangeException;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import static org.junit.jupiter.api.Assertions.*;

class CatalogTransactionFailureTest {
    @Test void productCapacityFailureRemainsRetryableWhileConditionalFailureIsConflict() {
        var response = new AtomicReference<TransactionCanceledException>();
        var client = client(response);
        var repository = new DynamoProductRepository(client, "products", "variants");
        var now = Instant.now();
        var product = Product.createDraft(new ProductId("p1"), new CategoryId("c1"), "Product", "product", null, null, null, new EmployeeId("e1"), now);
        var capacity = failure("ProvisionedThroughputExceeded");
        response.set(capacity);
        assertSame(capacity, assertThrows(TransactionCanceledException.class, () -> repository.save(product, now)));
        response.set(failure("ConditionalCheckFailed"));
        assertThrows(ConcurrentCatalogChangeException.class, () -> repository.save(product, now));
    }

    @Test void categoryMoveCapacityFailureIsNotMisreportedAsBusinessConflict() {
        var response = new AtomicReference<TransactionCanceledException>();
        var client = client(response);
        var repository = new DynamoCategoryRepository(client, "categories");
        var now = Instant.now();
        var category = Category.createDraft(new CategoryId("c1"), null, "Category", "category", now, new EmployeeId("e1"));
        var capacity = failure("ProvisionedThroughputExceeded");
        response.set(capacity);
        assertSame(capacity, assertThrows(TransactionCanceledException.class, () -> repository.move(category, List.of(), now)));
        response.set(failure("TransactionConflict"));
        assertThrows(ConcurrentCatalogChangeException.class, () -> repository.move(category, List.of(), now));
    }

    private TransactionCanceledException failure(String code) {
        return TransactionCanceledException.builder().cancellationReasons(CancellationReason.builder().code(code).build()).build();
    }

    private DynamoDbClient client(AtomicReference<TransactionCanceledException> failure) {
        return new DynamoDbClient() {
            @Override public String serviceName() { return "dynamodb"; }
            @Override public void close() { }
            @Override public TransactWriteItemsResponse transactWriteItems(TransactWriteItemsRequest request) {
                throw failure.get();
            }
        };
    }
}
