package com.luxeretail.category.presentation.rest;

import com.luxeretail.category.application.port.inbound.GetCategoryUseCase;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class GetCategoryController {
    private final GetCategoryUseCase getCategory;

    GetCategoryController(GetCategoryUseCase getCategory) {
        this.getCategory = getCategory;
    }

    @GetMapping("/api/products/categories/{categoryId}")
    GetCategoryUseCase.Result get(@PathVariable @NotBlank String categoryId) {
        try {
            return getCategory.execute(categoryId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        } catch (IllegalArgumentException invalidId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, invalidId.getMessage(), invalidId);
        }
    }
}
