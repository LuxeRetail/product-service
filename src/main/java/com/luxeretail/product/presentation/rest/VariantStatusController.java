package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.ChangeVariantStatusUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class VariantStatusController {
    private final ChangeVariantStatusUseCase status;
    VariantStatusController(ChangeVariantStatusUseCase status) { this.status = status; }
    @PutMapping("/api/products/{id}/variants/{sku}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable String id, @PathVariable String sku, @RequestBody Request request) {
        status.execute(id, sku, request.status());
    }
    record Request(String status) {}
}
