package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.EditVariantUseCase;
import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.valueobject.*;
import com.luxeretail.shared.application.CatalogNotFoundException;
import java.time.Clock;
import java.util.Map;
public final class EditVariantService implements EditVariantUseCase {
    private final ProductRepository products;
    private final Clock clock;
    public EditVariantService(ProductRepository products, Clock clock) { this.products = products; this.clock = clock; }
    public void execute(String id, String sku, Command command) {
        var current = products.findById(new ProductId(id)).orElseThrow(() -> new CatalogNotFoundException("Product not found"));
        if (!current.variants().containsKey(new Sku(sku))) { throw new CatalogNotFoundException("Variant not found"); }
        products.save(current.reviseVariant(new Sku(sku), command.variantName(),
                command.optionValues() == null ? Map.of() : command.optionValues(), command.weightGrams(), clock.instant()), current.updatedAt());
    }
}
