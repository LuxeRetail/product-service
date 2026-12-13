package com.luxeretail.product.application.service;
import com.luxeretail.product.application.port.inbound.CreateProductUseCase;
import com.luxeretail.product.application.port.outbound.*;
import com.luxeretail.product.domain.Product;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.time.Clock;
import java.util.UUID;
public final class CreateProductService implements CreateProductUseCase {
    private final ProductRepository products;
    private final CategoryCatalog categories;
    private final Clock clock;
    private final com.luxeretail.shared.application.EmployeeDirectory employees;
    public CreateProductService(ProductRepository products, CategoryCatalog categories, Clock clock, com.luxeretail.shared.application.EmployeeDirectory employees) {
        this.products = products;
        this.categories = categories;
        this.clock = clock;
        this.employees = employees;
    }
    public String execute(Command command) {
        employees.requireActive(command.employeeId());
        var product = Product.createDraft(new ProductId(UUID.randomUUID().toString()), new CategoryId(command.categoryId()),
                command.name(), command.slug(), command.description(), command.brand(), command.imageUrl(), new EmployeeId(command.employeeId()), clock.instant());
        categories.requireAssignable(command.categoryId());
        products.add(product);
        return product.productId().value();
    }
}
