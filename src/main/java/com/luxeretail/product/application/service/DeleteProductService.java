package com.luxeretail.product.application.service;

import com.luxeretail.product.application.port.inbound.DeleteProductUseCase;
import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.Product;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.product.domain.valueobject.Sku;
import com.luxeretail.shared.application.CatalogNotFoundException;
import com.luxeretail.shared.domain.CatalogStatus;
import java.time.Clock;

/** Permanent removal. The gateway also refuses it while inventory still holds stock. */
public final class DeleteProductService implements DeleteProductUseCase {
    private final ProductRepository products;
    private final Clock clock;

    public DeleteProductService(ProductRepository products, Clock clock) {
        this.products = products;
        this.clock = clock;
    }

    @Override
    public void deleteProduct(String productId) {
        var product = require(productId);
        if (product.status() == CatalogStatus.ACTIVE) {
            throw new IllegalStateException("Unpublish the product before deleting it");
        }
        products.delete(product);
    }

    @Override
    public void deleteVariant(String productId, String sku) {
        var product = require(productId);
        var code = new Sku(sku);
        products.deleteVariant(product.removeVariant(code, clock.instant()), code, product.updatedAt());
    }

    private Product require(String productId) {
        return products.findById(new ProductId(productId))
                .orElseThrow(() -> new CatalogNotFoundException("Product not found"));
    }
}
