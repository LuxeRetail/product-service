package com.luxeretail.category.application.port.inbound;

import java.time.Instant;
import java.util.Optional;

public interface GetCategoryUseCase {
    Optional<Result> execute(String categoryId);

    record Result(String categoryId, String parentCategoryId, String name, String slug, String status,
                  Instant createdAt, Instant updatedAt, String createdByEmployeeId) {}
}
