package com.luxeretail.category.application.error;

public final class ParentCategoryNotFoundException extends RuntimeException {
    public ParentCategoryNotFoundException() {
        super("Parent category was not found");
    }
}
