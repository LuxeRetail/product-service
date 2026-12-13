package com.luxeretail.product.application.port.inbound;
public interface EditProductUseCase {
    void execute(String id, Command command);
    record Command(String categoryId, String name, String slug, String description, String brand, String imageUrl) {}
}
