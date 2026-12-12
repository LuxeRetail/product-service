package com.luxeretail.category.presentation.rest;
import com.luxeretail.category.application.port.inbound.ChangeCategoryStatusUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class CategoryStatusController {
    private final ChangeCategoryStatusUseCase status;
    CategoryStatusController(ChangeCategoryStatusUseCase status) { this.status = status; }
    @PutMapping("/api/products/categories/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable @NotBlank String id, @Valid @RequestBody Request request) { status.execute(id, request.status()); }
    record Request(
            @NotBlank @Pattern(regexp="DRAFT|ACTIVE|INACTIVE|ARCHIVED") String status) {}
}
