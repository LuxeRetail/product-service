package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.EditProductUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class EditProductController {
    private final EditProductUseCase edit;
    EditProductController(EditProductUseCase edit) { this.edit = edit; }
    @PutMapping("/api/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable @NotBlank String id, @Valid @RequestBody Request request) {
        edit.execute(id, new EditProductUseCase.Command(request.categoryId(), request.name(), request.slug(), request.description(), request.brand(), request.imageUrl()));
    }
    record Request(
            @NotBlank String categoryId,
            @NotBlank String name,
            @NotBlank String slug,
            String description,
            String brand,
            String imageUrl) {}
}
