package com.luxeretail.product.domain.valueobject;

public record Sku(String value) {
    public Sku {
        if (value == null || value.isBlank() || value.length() > 80) {
            throw new IllegalArgumentException("SKU must be 1 to 80 characters");
        }
    }
}
