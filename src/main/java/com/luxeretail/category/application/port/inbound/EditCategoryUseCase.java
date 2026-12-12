package com.luxeretail.category.application.port.inbound;

public interface EditCategoryUseCase {
    void execute(String id, Command command);
    record Command(String name, String slug) {}
}
