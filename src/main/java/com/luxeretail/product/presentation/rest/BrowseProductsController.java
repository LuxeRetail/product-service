package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.BrowseProductsUseCase;
import com.luxeretail.shared.application.Page;
import org.springframework.web.bind.annotation.*;
@RestController
class BrowseProductsController {
    private final BrowseProductsUseCase browse;
    BrowseProductsController(BrowseProductsUseCase browse) { this.browse = browse; }
    @GetMapping("/api/products")
    Page<ProductResponse> execute(@RequestParam(required=false) String categoryId,
                                 @RequestParam(required=false) String status,
                                 @RequestParam(defaultValue="true") boolean storefront,
                                 @RequestParam(defaultValue="25") int limit,
                                 @RequestParam(required=false) String cursor) {
        var page = browse.execute(categoryId, status, storefront, limit, cursor);
        return new Page<>(page.items().stream().map(ProductResponse::from).toList(), page.nextCursor());
    }
}
