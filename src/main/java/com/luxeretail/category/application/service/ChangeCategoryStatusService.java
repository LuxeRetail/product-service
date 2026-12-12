package com.luxeretail.category.application.service;
import com.luxeretail.category.application.port.inbound.ChangeCategoryStatusUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.application.CatalogNotFoundException;
import com.luxeretail.shared.domain.CatalogStatus;
import java.time.Clock;
public final class ChangeCategoryStatusService implements ChangeCategoryStatusUseCase {
    private final CategoryRepository categories;
    private final Clock clock;
    public ChangeCategoryStatusService(CategoryRepository categories, Clock clock) {
        this.categories = categories;
        this.clock = clock;
    }
    public void execute(String id, String status) {
        if (status == null) { throw new IllegalArgumentException("Status is required"); }
        var current = categories.findById(new CategoryId(id)).orElseThrow(() -> new CatalogNotFoundException("Category not found"));
        var next = current.transitionTo(CatalogStatus.valueOf(status), clock.instant());
        if (next != current) { categories.update(next, current.updatedAt()); }
    }
}
