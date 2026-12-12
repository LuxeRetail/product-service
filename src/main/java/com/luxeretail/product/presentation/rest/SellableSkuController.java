package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.GetSellableSkuUseCase;
import com.luxeretail.shared.application.CatalogNotFoundException;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
@RestController
class SellableSkuController {
    private final GetSellableSkuUseCase lookup;
    SellableSkuController(GetSellableSkuUseCase lookup) { this.lookup = lookup; }
    @GetMapping("/api/products/variants/{sku}")
    GetSellableSkuUseCase.Result execute(@PathVariable @NotBlank String sku) {
        return lookup.execute(sku).orElseThrow(() -> new CatalogNotFoundException("Sellable SKU not found"));
    }
}
