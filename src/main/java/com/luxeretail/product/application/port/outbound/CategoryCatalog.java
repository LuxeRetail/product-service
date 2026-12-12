package com.luxeretail.product.application.port.outbound;
public interface CategoryCatalog {
    void requireAssignable(String categoryId);
    void requireActive(String categoryId);
    boolean isActive(String categoryId);
}
