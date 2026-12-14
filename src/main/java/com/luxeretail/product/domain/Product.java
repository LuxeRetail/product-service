package com.luxeretail.product.domain;

import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.product.domain.valueobject.Sku;
import com.luxeretail.shared.domain.CatalogStatus;
import java.time.Instant;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.util.Map;
import java.util.HashMap;
import com.luxeretail.product.domain.valueobject.Money;
import java.util.Objects;

public record Product(ProductId productId, CategoryId categoryId, String name, String slug, String description,
                      String brand, String imageUrl, CatalogStatus status, Instant createdAt, Instant updatedAt,
                      Map<Sku, ProductVariant> variants, EmployeeId createdByEmployeeId) {

    public static Product createDraft(ProductId id, CategoryId categoryId, String name, String slug,
                                      String description, String brand, String imageUrl, EmployeeId creator, Instant at) {
        Objects.requireNonNull(creator, "Creator employee ID");
        return new Product(id, categoryId, name, slug, description, brand, imageUrl, CatalogStatus.DRAFT, at, at, Map.of(), creator);
    }

    public Product {
        Objects.requireNonNull(productId, "Product ID");
        Objects.requireNonNull(categoryId, "Category ID");
        Objects.requireNonNull(status, "Product status");
        Objects.requireNonNull(createdAt, "Product creation time");
        Objects.requireNonNull(updatedAt, "Product update time");
        if (name == null || name.isBlank() || slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("Product name and slug are required");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Product update time cannot precede creation time");
        }
        variants = Map.copyOf(variants);
        for (var entry : variants.entrySet()) {
            ProductVariant variant = entry.getValue();
            if (!entry.getKey().equals(variant.sku()) || !productId.equals(variant.productId())) {
                throw new IllegalArgumentException("Variant SKU and product ID must match the aggregate");
            }
        }
    }


    public Product revise(CategoryId categoryId, String name, String slug, String description, String brand, String imageUrl, Instant at) {
        requireEditable(at);
        return new Product(productId, categoryId, name, slug, description, brand, imageUrl, status, createdAt, at, variants, createdByEmployeeId);
    }

    public Product withImageUrl(String imageUrl, Instant at) {
        requireEditable(at);
        if (imageUrl == null || imageUrl.isBlank()) { throw new IllegalArgumentException("Image URL is required"); }
        return new Product(productId, categoryId, name, slug, description, brand, imageUrl, status, createdAt, at, variants, createdByEmployeeId);
    }


    public Product addVariant(Sku sku, String variantName, Map<String, String> options, Money price, Instant at) {
        requireEditable(at);
        if (variants.containsKey(sku)) { throw new IllegalStateException("SKU already belongs to the product"); }
        if (variants.size() >= 98) { throw new IllegalStateException("A product supports at most 98 variants"); }
        return withVariant(new ProductVariant(sku, productId, variantName, options, price, CatalogStatus.DRAFT, at), at);
    }


    public Product reviseVariant(Sku sku, String name, Map<String, String> options, Instant at) {
        requireEditable(at);
        return withVariant(requireVariant(sku).revise(name, options, at), at);
    }


    public Product changeVariantPrice(Sku sku, Money price, Instant at) {
        requireEditable(at);
        return withVariant(requireVariant(sku).changePrice(price, at), at);
    }


    public Product changeVariantStatus(Sku sku, CatalogStatus next, Instant at) {
        requireEditable(at);
        var variant = requireVariant(sku);
        if (variant.status() == next) { return this; }
        var changed = withVariant(variant.transitionTo(next, at), at);
        if (status == CatalogStatus.ACTIVE && changed.variants().values().stream().noneMatch(value -> value.status() == CatalogStatus.ACTIVE)) {
            throw new IllegalStateException("An active product requires at least one active variant");
        }
        return changed;
    }


    public Product removeVariant(Sku sku, Instant at) {
        var variant = requireVariant(sku);
        if (status == CatalogStatus.ACTIVE && variant.status() == CatalogStatus.ACTIVE) {
            throw new IllegalStateException("Unpublish the variant or the product before deleting the variant");
        }
        if (at.isBefore(updatedAt)) { throw new IllegalArgumentException("Update time cannot move backwards"); }
        var next = new HashMap<>(variants);
        next.remove(sku);
        return new Product(productId, categoryId, name, slug, description, brand, imageUrl, status, createdAt, at, next, createdByEmployeeId);
    }

    public Product transitionTo(CatalogStatus next, Instant at) {
        status.requireTransitionTo(next);
        if (status == next) { return this; }
        requireEditable(at);
        if (next == CatalogStatus.ACTIVE && variants.values().stream().noneMatch(value -> value.status() == CatalogStatus.ACTIVE)) {
            throw new IllegalStateException("Publishing requires at least one active variant");
        }
        return new Product(productId, categoryId, name, slug, description, brand, imageUrl, next, createdAt, at, variants, createdByEmployeeId);
    }

    private Product withVariant(ProductVariant variant, Instant at) {
        var next = new HashMap<>(variants);
        next.put(variant.sku(), variant);
        return new Product(productId, categoryId, name, slug, description, brand, imageUrl, status, createdAt, at, next, createdByEmployeeId);
    }

    private ProductVariant requireVariant(Sku sku) {
        var variant = variants.get(sku);
        if (variant == null) { throw new IllegalArgumentException("SKU does not belong to this product"); }
        return variant;
    }

    private void requireEditable(Instant at) {
        if (status == CatalogStatus.ARCHIVED) { throw new IllegalStateException("Archived product cannot be changed"); }
        if (at.isBefore(updatedAt)) { throw new IllegalArgumentException("Update time cannot move backwards"); }
    }

    public boolean isSellable(Sku sku) {
        var variant = variants.get(Objects.requireNonNull(sku, "SKU"));
        return status == CatalogStatus.ACTIVE && variant != null && variant.status() == CatalogStatus.ACTIVE;
    }
}
