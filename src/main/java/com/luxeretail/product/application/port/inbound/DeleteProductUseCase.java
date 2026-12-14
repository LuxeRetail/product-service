package com.luxeretail.product.application.port.inbound;

public interface DeleteProductUseCase {
    void deleteProduct(String productId);

    void deleteVariant(String productId, String sku);
}
