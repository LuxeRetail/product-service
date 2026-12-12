package com.luxeretail.product.presentation.rest;

import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.valueobject.Sku;
import com.luxeretail.shared.application.CatalogNotFoundException;
import org.springframework.web.bind.annotation.*;

/** Identity lookup for stocking drafts; sellable lookup remains a separate contract. */
@RestController
class CatalogSkuController {
    private final ProductRepository products;
    CatalogSkuController(ProductRepository products) { this.products = products; }

    @GetMapping("/api/products/variants/{sku}/catalog")
    Result lookup(@PathVariable String sku) {
        var identity = new Sku(sku);
        var product = products.findBySku(identity)
                .orElseThrow(() -> new CatalogNotFoundException("Catalog SKU not found"));
        var variant = product.variants().get(identity);
        if (variant == null) { throw new CatalogNotFoundException("Catalog SKU not found"); }
        return new Result(sku, product.productId().value(), product.status().name(), variant.status().name());
    }

    record Result(String sku, String productId, String productStatus, String variantStatus) {}
}
