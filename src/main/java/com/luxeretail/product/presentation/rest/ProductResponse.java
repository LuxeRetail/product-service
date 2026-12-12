package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.domain.Product;
import com.luxeretail.product.domain.ProductVariant;
import java.time.Instant;
import java.util.*;
record ProductResponse(String productId, String categoryId, String name, String slug, String description, String brand,
                       String status, Instant createdAt, Instant updatedAt, String createdByEmployeeId, List<VariantResponse> variants) {
    static ProductResponse from(Product product) {
        return new ProductResponse(product.productId().value(), product.categoryId().value(), product.name(), product.slug(),
                product.description(), product.brand(), product.status().name(), product.createdAt(), product.updatedAt(),
                product.createdByEmployeeId() == null ? null : product.createdByEmployeeId().value(),
                product.variants().values().stream().sorted(Comparator.comparing(variant -> variant.sku().value())).map(VariantResponse::from).toList());
    }
    record VariantResponse(String sku, String productId, String variantName, Map<String, String> optionValues,
                           long unitPriceMinor, String currency, Integer weightGrams, String status, Instant updatedAt) {
        static VariantResponse from(ProductVariant variant) {
            return new VariantResponse(variant.sku().value(), variant.productId().value(), variant.variantName(),
                    variant.optionValues(), variant.unitPrice().minorUnits(), variant.unitPrice().currency().getCurrencyCode(),
                    variant.weightGrams(), variant.status().name(), variant.updatedAt());
        }
    }
}
