package com.luxeretail.category.presentation.rest;
import com.luxeretail.category.application.port.inbound.MoveCategoryUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class MoveCategoryController {
    private final MoveCategoryUseCase move;
    MoveCategoryController(MoveCategoryUseCase move) { this.move = move; }
    @PutMapping("/api/products/categories/{id}/parent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable String id, @RequestBody Request request) { move.execute(id, request.parentCategoryId()); }
    record Request(String parentCategoryId) {}
}
