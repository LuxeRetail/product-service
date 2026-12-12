package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.ChangeProductStatusUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class ProductStatusController {
    private final ChangeProductStatusUseCase status;
    ProductStatusController(ChangeProductStatusUseCase status) { this.status = status; }
    @PutMapping("/api/products/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable String id, @RequestBody Request request) { status.execute(id, request.status()); }
    record Request(String status) {}
}
