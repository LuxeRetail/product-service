package com.luxeretail.product.application.port.inbound;
import com.luxeretail.product.domain.Product;
import com.luxeretail.shared.application.Page;
public interface BrowseProductsUseCase {
    Page<Product> execute(String categoryId, String status, boolean storefront, int limit, String cursor);
}
