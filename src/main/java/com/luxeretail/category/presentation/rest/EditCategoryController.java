package com.luxeretail.category.presentation.rest;

import com.luxeretail.category.application.port.inbound.EditCategoryUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
class EditCategoryController {
    private final EditCategoryUseCase edit;
    EditCategoryController(EditCategoryUseCase edit) { this.edit = edit; }
    @PutMapping("/api/products/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable @NotBlank String id, @Valid @RequestBody Request request) {
        edit.execute(id, new EditCategoryUseCase.Command(request.name(), request.slug()));
    }
    record Request(
            @NotBlank String name,
            @NotBlank String slug) {}
}
