package com.luxeretail.category.presentation.rest;

import com.luxeretail.category.application.port.inbound.DeleteCategoryUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
class DeleteCategoryController {
    private final DeleteCategoryUseCase deletion;

    DeleteCategoryController(DeleteCategoryUseCase deletion) { this.deletion = deletion; }

    @DeleteMapping("/api/products/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable String id) { deletion.execute(id); }
}
