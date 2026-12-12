package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.GetProductUseCase;
import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.Product;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.shared.application.CatalogNotFoundException;
public final class GetProductService implements GetProductUseCase {
    private final ProductRepository products;
    public GetProductService(ProductRepository products) { this.products = products; }
    public Product execute(String id) {
        return products.findById(new ProductId(id)).orElseThrow(() -> new CatalogNotFoundException("Product not found"));
    }
}
