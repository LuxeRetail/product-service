package com.luxeretail.category.presentation.rest;
import com.luxeretail.category.application.port.inbound.ChangeCategoryStatusUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class CategoryStatusController {
    private final ChangeCategoryStatusUseCase status;
    CategoryStatusController(ChangeCategoryStatusUseCase status) { this.status = status; }
    @PutMapping("/api/products/categories/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable String id, @RequestBody Request request) { status.execute(id, request.status()); }
    record Request(String status) {}
}
