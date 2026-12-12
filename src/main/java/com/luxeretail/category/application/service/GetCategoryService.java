package com.luxeretail.category.application.service;

import com.luxeretail.category.application.port.inbound.GetCategoryUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.valueobject.CategoryId;
import java.util.Optional;

public final class GetCategoryService implements GetCategoryUseCase {
    private final CategoryRepository categories;

    public GetCategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    @Override
    public Optional<Result> execute(String categoryId) {
        return categories.findById(new CategoryId(categoryId)).map(category -> new Result(
                category.categoryId().value(),
                category.parentCategoryId() == null ? null : category.parentCategoryId().value(),
                category.name(), category.slug(), category.status().name(), category.createdAt(), category.updatedAt(),
                category.createdByEmployeeId() == null ? null : category.createdByEmployeeId().value()));
    }
}
