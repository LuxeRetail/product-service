package com.luxeretail.product.application.port.outbound;
import com.luxeretail.product.domain.Product;
public interface ProductRepository {
    void add(Product product);
}
