package com.luxeretail.product.domain;

import com.luxeretail.product.domain.valueobject.Money;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.product.domain.valueobject.Sku;
import com.luxeretail.shared.domain.CatalogStatus;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

public record ProductVariant(Sku sku, ProductId productId, String variantName, Map<String, String> optionValues,
                             Money unitPrice, CatalogStatus status, Instant updatedAt) {

    ProductVariant revise(String name, Map<String, String> options, Instant at) {
        if (status == CatalogStatus.ARCHIVED) { throw new IllegalStateException("Archived variant cannot be changed"); }
        return new ProductVariant(sku, productId, name, options, unitPrice, status, at);
    }


    ProductVariant changePrice(Money price, Instant at) {
        if (status == CatalogStatus.ARCHIVED) { throw new IllegalStateException("Archived variant cannot be repriced"); }
        return new ProductVariant(sku, productId, variantName, optionValues, price, status, at);
    }


    ProductVariant transitionTo(CatalogStatus next, Instant at) {
        status.requireTransitionTo(next);
        return new ProductVariant(sku, productId, variantName, optionValues, unitPrice, next, at);
    }

    public ProductVariant {
        Objects.requireNonNull(sku, "SKU");
        Objects.requireNonNull(productId, "Product ID");
        Objects.requireNonNull(unitPrice, "Price");
        Objects.requireNonNull(status, "Variant status");
        Objects.requireNonNull(updatedAt, "Variant update time");
        if (optionValues == null || optionValues.entrySet().stream().anyMatch(entry ->
                entry.getKey() == null || entry.getKey().isBlank() || entry.getValue() == null || entry.getValue().isBlank())) {
            throw new IllegalArgumentException("Variant options require nonblank names and values");
        }
        optionValues = Map.copyOf(optionValues);
    }
}
