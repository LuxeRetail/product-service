package com.luxeretail.category.application.port.inbound;
public interface MoveCategoryUseCase {
    void execute(String categoryId, String parentCategoryId);
}
