package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.ChangeVariantStatusUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class VariantStatusController {
    private final ChangeVariantStatusUseCase status;
    VariantStatusController(ChangeVariantStatusUseCase status) { this.status = status; }
    @PutMapping("/api/products/{id}/variants/{sku}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable @NotBlank String id, @PathVariable @NotBlank String sku, @Valid @RequestBody Request request) {
        status.execute(id, sku, request.status());
    }
    record Request(
            @NotBlank @Pattern(regexp="DRAFT|ACTIVE|INACTIVE|ARCHIVED") String status) {}
}
