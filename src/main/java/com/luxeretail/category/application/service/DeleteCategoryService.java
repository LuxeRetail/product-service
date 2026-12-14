package com.luxeretail.category.application.service;

import com.luxeretail.category.application.port.inbound.DeleteCategoryUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.application.port.outbound.CategoryUsage;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.application.CatalogNotFoundException;

public final class DeleteCategoryService implements DeleteCategoryUseCase {
    private final CategoryRepository categories;
    private final CategoryUsage usage;

    public DeleteCategoryService(CategoryRepository categories, CategoryUsage usage) {
        this.categories = categories;
        this.usage = usage;
    }

    @Override
    public void execute(String categoryId) {
        var category = categories.findById(new CategoryId(categoryId))
                .orElseThrow(() -> new CatalogNotFoundException("Category not found"));
        if (categories.hasChildren(category.categoryId())) {
            throw new IllegalStateException("Delete or move its subcategories first");
        }
        if (usage.hasProducts(categoryId)) {
            throw new IllegalStateException("Delete or move its products first");
        }
        categories.delete(category);
    }
}
