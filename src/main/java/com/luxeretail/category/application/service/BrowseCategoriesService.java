package com.luxeretail.category.application.service;
import com.luxeretail.category.application.port.inbound.BrowseCategoriesUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.application.*;
import com.luxeretail.shared.domain.CatalogStatus;
import java.util.*;
public final class BrowseCategoriesService implements BrowseCategoriesUseCase {
    private final CategoryRepository categories;
    public BrowseCategoriesService(CategoryRepository categories) { this.categories = categories; }
    public Page<Category> list(String parentId, String status, int limit, String cursor) {
        if (limit < 1 || limit > 100) { throw new IllegalArgumentException("Limit must be 1 to 100"); }
        if (status != null) { CatalogStatus.valueOf(status); }
        return categories.list(parentId, status, limit, cursor);
    }
    public List<Category> breadcrumb(String id) {
        var visited = new HashSet<CategoryId>();
        var result = new ArrayList<Category>();
        var current = new CategoryId(id);
        while (current != null) {
            if (!visited.add(current)) { throw new IllegalStateException("Category hierarchy contains a cycle"); }
            var category = categories.findById(current).orElseThrow(() -> new CatalogNotFoundException("Category not found"));
            result.add(category);
            current = category.parentCategoryId();
        }
        Collections.reverse(result);
        return List.copyOf(result);
    }
}
