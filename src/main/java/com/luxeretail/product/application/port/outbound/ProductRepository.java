package com.luxeretail.product.application.port.outbound;
import com.luxeretail.product.domain.Product;
public interface ProductRepository {
    void add(Product product);
    java.util.Optional<Product> findBySku(com.luxeretail.product.domain.valueobject.Sku sku);
    com.luxeretail.shared.application.Page<Product> list(String categoryId, String status, int limit, String cursor);
    void save(Product product, java.time.Instant expectedUpdatedAt);
    java.util.Optional<Product> findById(com.luxeretail.product.domain.valueobject.ProductId id);
    boolean existsInCategory(String categoryId);
    /** Removes the product and all its variants. */
    void delete(Product product);
    /** Saves the product without this variant and removes the variant row. */
    void deleteVariant(Product remaining, com.luxeretail.product.domain.valueobject.Sku sku, java.time.Instant expectedUpdatedAt);
}
