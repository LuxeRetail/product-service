package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.SetVariantPriceUseCase;
import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.valueobject.*;
import com.luxeretail.shared.application.CatalogNotFoundException;
import java.time.Clock;
import java.util.Currency;
public final class SetVariantPriceService implements SetVariantPriceUseCase {
    private final ProductRepository products;
    private final Clock clock;
    public SetVariantPriceService(ProductRepository products, Clock clock) { this.products = products; this.clock = clock; }
    public void execute(String id, String sku, Long amount, String currency) {
        if (amount == null || currency == null) { throw new IllegalArgumentException("Price and currency are required"); }
        var current = products.findById(new ProductId(id)).orElseThrow(() -> new CatalogNotFoundException("Product not found"));
        if (!current.variants().containsKey(new Sku(sku))) { throw new CatalogNotFoundException("Variant not found"); }
        products.save(current.changeVariantPrice(new Sku(sku), new Money(amount, Currency.getInstance(currency)), clock.instant()), current.updatedAt());
    }
}
