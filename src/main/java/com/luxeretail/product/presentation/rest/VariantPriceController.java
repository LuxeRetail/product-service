package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.SetVariantPriceUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class VariantPriceController {
    private final SetVariantPriceUseCase price;
    VariantPriceController(SetVariantPriceUseCase price) { this.price = price; }
    @PutMapping("/api/products/{id}/variants/{sku}/price")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable String id, @PathVariable String sku, @RequestBody Request request) {
        price.execute(id, sku, request.unitPriceMinor(), request.currency());
    }
    record Request(Long unitPriceMinor, String currency) {}
}
