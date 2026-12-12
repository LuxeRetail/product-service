package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.ChangeVariantStatusUseCase;
import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.valueobject.*;
import com.luxeretail.shared.application.CatalogNotFoundException;
import com.luxeretail.shared.domain.CatalogStatus;
import java.time.Clock;
public final class ChangeVariantStatusService implements ChangeVariantStatusUseCase {
    private final ProductRepository products;
    private final Clock clock;
    public ChangeVariantStatusService(ProductRepository products, Clock clock) { this.products = products; this.clock = clock; }
    public void execute(String id, String sku, String status) {
        if (status == null) { throw new IllegalArgumentException("Status is required"); }
        var current = products.findById(new ProductId(id)).orElseThrow(() -> new CatalogNotFoundException("Product not found"));
        if (!current.variants().containsKey(new Sku(sku))) { throw new CatalogNotFoundException("Variant not found"); }
        var next = current.changeVariantStatus(new Sku(sku), CatalogStatus.valueOf(status), clock.instant());
        if (next != current) { products.save(next, current.updatedAt()); }
    }
}
