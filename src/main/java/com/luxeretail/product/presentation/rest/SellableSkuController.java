package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.GetSellableSkuUseCase;
import com.luxeretail.shared.application.CatalogNotFoundException;
import org.springframework.web.bind.annotation.*;
@RestController
class SellableSkuController {
    private final GetSellableSkuUseCase lookup;
    SellableSkuController(GetSellableSkuUseCase lookup) { this.lookup = lookup; }
    @GetMapping("/api/products/variants/{sku}")
    GetSellableSkuUseCase.Result execute(@PathVariable String sku) {
        return lookup.execute(sku).orElseThrow(() -> new CatalogNotFoundException("Sellable SKU not found"));
    }
}
