package com.luxeretail.category.application.service;

import com.luxeretail.category.application.error.ParentCategoryNotFoundException;
import com.luxeretail.category.application.port.inbound.CreateCategoryUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.time.Clock;
import java.util.UUID;

public final class CreateCategoryService implements CreateCategoryUseCase {
    private final CategoryRepository categories;
    private final Clock clock;
    private final com.luxeretail.shared.application.EmployeeDirectory employees;

    public CreateCategoryService(CategoryRepository categories, Clock clock, com.luxeretail.shared.application.EmployeeDirectory employees) {
        this.categories = categories;
        this.clock = clock;
        this.employees = employees;
    }

    @Override
    public CategoryId execute(Command command) {
        employees.requireActive(command.employeeId());
        CategoryId id = new CategoryId(UUID.randomUUID().toString());
        CategoryId parentId = command.parentCategoryId() == null ? null : new CategoryId(command.parentCategoryId());
        Category category = Category.createDraft(id, parentId, command.name(), command.slug(), clock.instant(), new EmployeeId(command.employeeId()));
        if (parentId != null && !categories.existsById(parentId)) {
            throw new ParentCategoryNotFoundException();
        }
        categories.add(category);
        return id;
    }
}
