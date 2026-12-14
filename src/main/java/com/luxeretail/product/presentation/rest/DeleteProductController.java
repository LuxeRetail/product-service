package com.luxeretail.product.presentation.rest;

import com.luxeretail.product.application.port.inbound.DeleteProductUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
class DeleteProductController {
    private final DeleteProductUseCase deletion;

    DeleteProductController(DeleteProductUseCase deletion) { this.deletion = deletion; }

    @DeleteMapping("/api/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void product(@PathVariable String id) { deletion.deleteProduct(id); }

    @DeleteMapping("/api/products/{id}/variants/{sku}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void variant(@PathVariable String id, @PathVariable String sku) { deletion.deleteVariant(id, sku); }
}
