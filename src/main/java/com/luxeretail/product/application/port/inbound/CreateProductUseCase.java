package com.luxeretail.product.application.port.inbound;
public interface CreateProductUseCase {
    String execute(Command command);
    record Command(String categoryId, String name, String slug, String description, String brand, String imageUrl, String employeeId) {}
}
