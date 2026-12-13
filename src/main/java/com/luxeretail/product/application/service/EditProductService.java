package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.EditProductUseCase;
import com.luxeretail.product.application.port.outbound.*;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.application.CatalogNotFoundException;
import java.time.Clock;
public final class EditProductService implements EditProductUseCase {
    private final ProductRepository products;
    private final CategoryCatalog categories;
    private final Clock clock;
    public EditProductService(ProductRepository products, CategoryCatalog categories, Clock clock) {
        this.products = products; this.categories = categories; this.clock = clock;
    }
    public void execute(String id, Command command) {
        var current = products.findById(new ProductId(id)).orElseThrow(() -> new CatalogNotFoundException("Product not found"));
        var next = current.revise(new CategoryId(command.categoryId()), command.name(), command.slug(),
                command.description(), command.brand(), command.imageUrl(), clock.instant());
        categories.requireAssignable(command.categoryId());
        if (next.status() == com.luxeretail.shared.domain.CatalogStatus.ACTIVE) { categories.requireActive(command.categoryId()); }
        products.save(next, current.updatedAt());
    }
}
