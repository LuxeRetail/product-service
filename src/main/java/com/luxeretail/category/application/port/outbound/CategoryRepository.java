package com.luxeretail.category.application.port.outbound;

import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;

public interface CategoryRepository {
    java.util.Optional<Category> findById(CategoryId id);

    boolean existsById(CategoryId id);

    void add(Category category);

    void update(Category category, java.time.Instant expectedUpdatedAt);
}
