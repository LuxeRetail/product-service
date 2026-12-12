package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.CreateProductUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class CreateProductController {
    private final CreateProductUseCase create;
    CreateProductController(CreateProductUseCase create) { this.create = create; }
    @PostMapping("/api/products")
    @ResponseStatus(HttpStatus.CREATED)
    Response execute(@RequestBody Request request) {
        return new Response(create.execute(new CreateProductUseCase.Command(request.categoryId(), request.name(), request.slug(),
                request.description(), request.brand(), request.employeeId())));
    }
    record Request(String categoryId, String name, String slug, String description, String brand, String employeeId) {}
    record Response(String productId) {}
}
