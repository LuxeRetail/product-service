package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.GetSellableSkuUseCase;
import com.luxeretail.product.application.port.outbound.*;
import com.luxeretail.product.domain.valueobject.Sku;
import java.util.Optional;
public final class GetSellableSkuService implements GetSellableSkuUseCase {
    private final ProductRepository products;
    private final CategoryCatalog categories;
    public GetSellableSkuService(ProductRepository products, CategoryCatalog categories) {
        this.products = products;
        this.categories = categories;
    }
    public Optional<Result> execute(String sku) {
        var id = new Sku(sku);
        return products.findBySku(id).filter(product -> product.isSellable(id))
                .filter(product -> categories.isActive(product.categoryId().value()))
                .map(product -> {
                    var variant = product.variants().get(id);
                    return new Result(sku, product.productId().value(), product.name(), variant.variantName(),
                            variant.unitPrice().minorUnits(), variant.unitPrice().currency().getCurrencyCode());
                });
    }
}
