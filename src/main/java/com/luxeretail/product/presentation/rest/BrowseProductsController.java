package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.BrowseProductsUseCase;
import com.luxeretail.shared.application.Page;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;
@RestController
class BrowseProductsController {
    private final BrowseProductsUseCase browse;
    BrowseProductsController(BrowseProductsUseCase browse) { this.browse = browse; }
    @GetMapping("/api/products")
    Page<ProductResponse> execute(@RequestParam(required=false) @Pattern(regexp="(?s).*\\S.*") String categoryId,
                                 @RequestParam(required=false) @Pattern(regexp="DRAFT|ACTIVE|INACTIVE|ARCHIVED") String status,
                                 @RequestParam(defaultValue="true") boolean storefront,
                                 @RequestParam(defaultValue="25") @Min(1) @Max(100) int limit,
                                 @RequestParam(required=false) @Pattern(regexp="(?s).*\\S.*") String cursor) {
        var page = browse.execute(categoryId, status, storefront, limit, cursor);
        return new Page<>(page.items().stream().map(ProductResponse::from).toList(), page.nextCursor());
    }
}
