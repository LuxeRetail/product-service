package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.GetProductUseCase;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
@RestController
class GetProductController {
    private final GetProductUseCase get;
    GetProductController(GetProductUseCase get) { this.get = get; }
    @GetMapping("/api/products/{id}")
    ProductResponse execute(@PathVariable @NotBlank String id) { return ProductResponse.from(get.execute(id)); }
}
