package com.luxeretail.category.presentation.rest;
import com.luxeretail.category.application.port.inbound.BrowseCategoriesUseCase;
import com.luxeretail.shared.application.Page;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
@RestController
class BrowseCategoriesController {
    private final BrowseCategoriesUseCase browse;
    BrowseCategoriesController(BrowseCategoriesUseCase browse) { this.browse = browse; }
    @GetMapping("/api/products/categories")
    Page<Response> list(@RequestParam(required=false) String parentCategoryId, @RequestParam(required=false) String status,
                        @RequestParam(defaultValue="25") int limit, @RequestParam(required=false) String cursor) {
        var page = browse.list(parentCategoryId, status, limit, cursor);
        return new Page<>(page.items().stream().map(Response::from).toList(), page.nextCursor());
    }
    @GetMapping("/api/products/categories/{id}/breadcrumb")
    List<Response> breadcrumb(@PathVariable String id) { return browse.breadcrumb(id).stream().map(Response::from).toList(); }
    record Response(String categoryId, String parentCategoryId, String name, String slug, String status,
                    Instant createdAt, Instant updatedAt, String createdByEmployeeId) {
        static Response from(com.luxeretail.category.domain.Category category) {
            return new Response(category.categoryId().value(), category.parentCategoryId() == null ? null : category.parentCategoryId().value(),
                    category.name(), category.slug(), category.status().name(), category.createdAt(), category.updatedAt(),
                    category.createdByEmployeeId() == null ? null : category.createdByEmployeeId().value());
        }
    }
}
