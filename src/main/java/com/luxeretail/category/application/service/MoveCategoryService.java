package com.luxeretail.category.application.service;

import com.luxeretail.category.application.port.inbound.MoveCategoryUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.application.CatalogNotFoundException;
import java.time.Clock;
import java.util.*;

public final class MoveCategoryService implements MoveCategoryUseCase {
    private final CategoryRepository categories;
    private final Clock clock;
    public MoveCategoryService(CategoryRepository categories, Clock clock) {
        this.categories = categories;
        this.clock = clock;
    }
    public void execute(String categoryId, String parentCategoryId) {
        var id = new CategoryId(categoryId);
        var current = categories.findById(id).orElseThrow(() -> new CatalogNotFoundException("Category not found"));
        var parent = parentCategoryId == null ? null : new CategoryId(parentCategoryId);
        var visited = new HashSet<CategoryId>();
        visited.add(id);
        var ancestors = new ArrayList<Category>();
        var cursor = parent;
        while (cursor != null) {
            if (!visited.add(cursor)) { throw new IllegalStateException("Category move would create a cycle"); }
            if (ancestors.size() >= 98) { throw new IllegalStateException("Category hierarchy exceeds supported depth"); }
            var ancestor = categories.findById(cursor).orElseThrow(() -> new CatalogNotFoundException("Parent category not found"));
            ancestors.add(ancestor);
            cursor = ancestor.parentCategoryId();
        }
        categories.move(current.moveUnder(parent, clock.instant()), ancestors, current.updatedAt());
    }
}
