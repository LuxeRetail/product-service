package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.BrowseProductsUseCase;
import com.luxeretail.product.application.port.outbound.*;
import com.luxeretail.product.domain.Product;
import com.luxeretail.shared.application.Page;
import com.luxeretail.shared.domain.CatalogStatus;
import java.util.Map;
import java.util.stream.Collectors;
public final class BrowseProductsService implements BrowseProductsUseCase {
    private final ProductRepository products;
    private final CategoryCatalog categories;
    public BrowseProductsService(ProductRepository products, CategoryCatalog categories) {
        this.products = products;
        this.categories = categories;
    }
    public Page<Product> execute(String categoryId, String status, boolean storefront, int limit, String cursor) {
        if (limit < 1 || limit > 100) { throw new IllegalArgumentException("Limit must be 1 to 100"); }
        if (status != null) { CatalogStatus.valueOf(status); }
        if (storefront && status != null && !status.equals("ACTIVE")) { throw new IllegalArgumentException("Storefront status must be ACTIVE"); }
        var page = products.list(categoryId, storefront ? "ACTIVE" : status, limit, cursor);
        if (!storefront) { return page; }
        var visible = page.items().stream().filter(product -> product.status() == CatalogStatus.ACTIVE)
                .filter(product -> categories.isActive(product.categoryId().value()))
                .filter(product -> product.variants().values().stream().anyMatch(variant -> variant.status() == CatalogStatus.ACTIVE))
                .map(product -> new Product(product.productId(), product.categoryId(), product.name(), product.slug(),
                        product.description(), product.brand(), product.imageUrl(), product.status(), product.createdAt(), product.updatedAt(),
                        product.variants().entrySet().stream().filter(entry -> entry.getValue().status() == CatalogStatus.ACTIVE)
                                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue)),
                        product.createdByEmployeeId())).toList();
        return new Page<>(visible, page.nextCursor());
    }
}
