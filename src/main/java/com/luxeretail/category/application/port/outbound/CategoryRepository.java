package com.luxeretail.category.application.port.outbound;

import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;

public interface CategoryRepository {
    boolean existsById(CategoryId id);

    void add(Category category);
}
