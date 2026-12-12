package com.luxeretail.category.presentation.rest;

import com.luxeretail.category.application.error.ParentCategoryNotFoundException;
import com.luxeretail.category.application.port.inbound.CreateCategoryUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class CreateCategoryController {
    private final CreateCategoryUseCase createCategory;

    CreateCategoryController(CreateCategoryUseCase createCategory) {
        this.createCategory = createCategory;
    }

    @PostMapping("/api/products/categories")
    @ResponseStatus(HttpStatus.CREATED)
    CreateCategoryResponse create(@Valid @RequestBody CreateCategoryRequest request) {
        try {
            var id = createCategory.execute(new CreateCategoryUseCase.Command(
                    request.name(), request.slug(), request.parentCategoryId(), request.employeeId()));
            return new CreateCategoryResponse(id.value());
        } catch (ParentCategoryNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    record CreateCategoryRequest(
            @NotBlank String name,
            @NotBlank String slug,
            @Pattern(regexp="(?s).*\\S.*") String parentCategoryId,
            @NotBlank String employeeId) {}

    record CreateCategoryResponse(String categoryId) {}
}
