package com.luxeretail.category.application.port.inbound;
import com.luxeretail.category.domain.Category;
import com.luxeretail.shared.application.Page;
import java.util.List;
public interface BrowseCategoriesUseCase {
    Page<Category> list(String parentId, String status, int limit, String cursor);
    List<Category> breadcrumb(String id);
}
