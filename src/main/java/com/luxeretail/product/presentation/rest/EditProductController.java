package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.EditProductUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class EditProductController {
    private final EditProductUseCase edit;
    EditProductController(EditProductUseCase edit) { this.edit = edit; }
    @PutMapping("/api/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable String id, @RequestBody Request request) {
        edit.execute(id, new EditProductUseCase.Command(request.categoryId(), request.name(), request.slug(), request.description(), request.brand()));
    }
    record Request(String categoryId, String name, String slug, String description, String brand) {}
}
