package com.luxeretail.category.application.port.inbound;

import com.luxeretail.category.domain.valueobject.CategoryId;

public interface CreateCategoryUseCase {
    CategoryId execute(Command command);

    record Command(String name, String slug, String parentCategoryId, String employeeId) {}
}
