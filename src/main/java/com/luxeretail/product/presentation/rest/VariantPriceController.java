package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.SetVariantPriceUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class VariantPriceController {
    private final SetVariantPriceUseCase price;
    VariantPriceController(SetVariantPriceUseCase price) { this.price = price; }
    @PutMapping("/api/products/{id}/variants/{sku}/price")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable @NotBlank String id, @PathVariable @NotBlank String sku, @Valid @RequestBody Request request) {
        price.execute(id, sku, request.unitPriceMinor(), request.currency());
    }
    record Request(
            @NotNull @PositiveOrZero Long unitPriceMinor,
            @NotBlank @Pattern(regexp="[A-Z]{3}") String currency) {}
}
