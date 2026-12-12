package com.luxeretail.product.application.port.outbound;
import com.luxeretail.product.domain.Product;
public interface ProductRepository {
    void add(Product product);
    void save(Product product, java.time.Instant expectedUpdatedAt);
    java.util.Optional<Product> findById(com.luxeretail.product.domain.valueobject.ProductId id);
}
