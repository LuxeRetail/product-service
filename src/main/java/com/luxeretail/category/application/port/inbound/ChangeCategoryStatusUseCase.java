package com.luxeretail.category.application.port.inbound;
public interface ChangeCategoryStatusUseCase {
    void execute(String categoryId, String status);
}
