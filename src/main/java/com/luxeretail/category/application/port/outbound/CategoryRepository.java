package com.luxeretail.category.application.port.outbound;

import com.luxeretail.category.domain.Category;
import com.luxeretail.category.domain.valueobject.CategoryId;

public interface CategoryRepository {
    java.util.Optional<Category> findById(CategoryId id);

    com.luxeretail.shared.application.Page<Category> list(String parentId, String status, int limit, String cursor);

    boolean existsById(CategoryId id);

    boolean hasChildren(CategoryId id);

    void delete(Category category);

    void add(Category category);

    void move(Category category, java.util.List<Category> ancestors, java.time.Instant expectedUpdatedAt);

    void update(Category category, java.time.Instant expectedUpdatedAt);
}
