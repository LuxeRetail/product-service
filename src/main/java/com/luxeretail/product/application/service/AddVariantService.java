package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.AddVariantUseCase;
import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.valueobject.*;
import com.luxeretail.shared.application.CatalogNotFoundException;
import java.time.Clock;
import java.util.*;
public final class AddVariantService implements AddVariantUseCase {
    private final ProductRepository products;
    private final Clock clock;
    public AddVariantService(ProductRepository products, Clock clock) { this.products = products; this.clock = clock; }
    public void execute(String id, Command command) {
        if (command.unitPriceMinor() == null || command.currency() == null) { throw new IllegalArgumentException("Price and currency are required"); }
        var current = products.findById(new ProductId(id)).orElseThrow(() -> new CatalogNotFoundException("Product not found"));
        var next = current.addVariant(new Sku(command.sku()), command.variantName(),
                command.optionValues() == null ? Map.of() : command.optionValues(),
                new Money(command.unitPriceMinor(), Currency.getInstance(command.currency())), command.weightGrams(), clock.instant());
        products.save(next, current.updatedAt());
    }
}
