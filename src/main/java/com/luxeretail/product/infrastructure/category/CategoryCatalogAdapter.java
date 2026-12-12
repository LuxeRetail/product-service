package com.luxeretail.product.infrastructure.category;
import com.luxeretail.product.application.port.outbound.CategoryCatalog;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.application.CatalogNotFoundException;
import com.luxeretail.shared.domain.CatalogStatus;
import java.util.HashSet;
public final class CategoryCatalogAdapter implements CategoryCatalog {
    private final CategoryRepository categories;
    public CategoryCatalogAdapter(CategoryRepository categories) { this.categories = categories; }
    public void requireAssignable(String id) {
        var category = categories.findById(new CategoryId(id)).orElseThrow(() -> new CatalogNotFoundException("Category not found"));
        if (category.status() == CatalogStatus.ARCHIVED) { throw new IllegalStateException("Category is archived"); }
    }
    public void requireActive(String id) {
        var visited = new HashSet<CategoryId>();
        var cursor = new CategoryId(id);
        while (cursor != null) {
            if (!visited.add(cursor)) { throw new IllegalStateException("Category hierarchy contains a cycle"); }
            var category = categories.findById(cursor).orElseThrow(() -> new CatalogNotFoundException("Category not found"));
            if (category.status() != CatalogStatus.ACTIVE) { throw new IllegalStateException("Category hierarchy is not active"); }
            cursor = category.parentCategoryId();
        }
    }
}
