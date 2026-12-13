package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.CreateProductUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class CreateProductController {
    private final CreateProductUseCase create;
    CreateProductController(CreateProductUseCase create) { this.create = create; }
    @PostMapping("/api/products")
    @ResponseStatus(HttpStatus.CREATED)
    Response execute(@Valid @RequestBody Request request) {
        return new Response(create.execute(new CreateProductUseCase.Command(request.categoryId(), request.name(), request.slug(),
                request.description(), request.brand(), request.imageUrl(), request.employeeId())));
    }
    record Request(
            @NotBlank String categoryId,
            @NotBlank String name,
            @NotBlank String slug,
            String description,
            String brand,
            String imageUrl,
            @NotBlank String employeeId) {}
    record Response(String productId) {}
}
