package com.luxeretail.category.application.service;

import com.luxeretail.category.application.port.inbound.EditCategoryUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.application.CatalogNotFoundException;
import java.time.Clock;

public final class EditCategoryService implements EditCategoryUseCase {
    private final CategoryRepository categories;
    private final Clock clock;
    public EditCategoryService(CategoryRepository categories, Clock clock) {
        this.categories = categories;
        this.clock = clock;
    }
    public void execute(String id, Command command) {
        var current = categories.findById(new CategoryId(id))
                .orElseThrow(() -> new CatalogNotFoundException("Category not found"));
        categories.update(current.revise(command.name(), command.slug(), clock.instant()), current.updatedAt());
    }
}
