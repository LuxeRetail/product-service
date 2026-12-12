package com.luxeretail.category.presentation.rest;
import com.luxeretail.category.application.port.inbound.MoveCategoryUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class MoveCategoryController {
    private final MoveCategoryUseCase move;
    MoveCategoryController(MoveCategoryUseCase move) { this.move = move; }
    @PutMapping("/api/products/categories/{id}/parent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable @NotBlank String id, @Valid @RequestBody Request request) { move.execute(id, request.parentCategoryId()); }
    record Request(
            @Pattern(regexp="(?s).*\\S.*") String parentCategoryId) {}
}
