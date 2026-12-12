package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.ChangeProductStatusUseCase;
import com.luxeretail.product.application.port.outbound.*;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.shared.application.CatalogNotFoundException;
import com.luxeretail.shared.domain.CatalogStatus;
import java.time.Clock;
public final class ChangeProductStatusService implements ChangeProductStatusUseCase {
    private final ProductRepository products;
    private final CategoryCatalog categories;
    private final Clock clock;
    public ChangeProductStatusService(ProductRepository products, CategoryCatalog categories, Clock clock) {
        this.products = products; this.categories = categories; this.clock = clock;
    }
    public void execute(String id, String status) {
        if (status == null) { throw new IllegalArgumentException("Status is required"); }
        var current = products.findById(new ProductId(id)).orElseThrow(() -> new CatalogNotFoundException("Product not found"));
        var next = current.transitionTo(CatalogStatus.valueOf(status), clock.instant());
        if (next.status() == CatalogStatus.ACTIVE) { categories.requireActive(next.categoryId().value()); }
        if (next != current) { products.save(next, current.updatedAt()); }
    }
}
