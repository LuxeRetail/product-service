package com.luxeretail.category.application.port.outbound;

/** Whether anything outside the category tree still refers to a category. */
public interface CategoryUsage {
    boolean hasProducts(String categoryId);
}
