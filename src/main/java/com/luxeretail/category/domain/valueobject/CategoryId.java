package com.luxeretail.category.domain.valueobject;

public record CategoryId(String value) {
    public CategoryId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Category ID is required");
        }
    }
}
