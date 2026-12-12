package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.AddVariantUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.Map;
@RestController
class AddVariantController {
    private final AddVariantUseCase add;
    AddVariantController(AddVariantUseCase add) { this.add = add; }
    @PostMapping("/api/products/{id}/variants")
    @ResponseStatus(HttpStatus.CREATED)
    void execute(@PathVariable @NotBlank String id, @Valid @RequestBody Request request) {
        add.execute(id, new AddVariantUseCase.Command(request.sku(), request.variantName(), request.optionValues(),
                request.unitPriceMinor(), request.currency(), request.weightGrams()));
    }
    record Request(
            @NotBlank String sku,
            @Pattern(regexp="(?s).*\\S.*") String variantName,
            Map<@NotBlank String, @NotBlank String> optionValues,
            @NotNull @PositiveOrZero Long unitPriceMinor,
            @NotBlank @Pattern(regexp="[A-Z]{3}") String currency,
            @PositiveOrZero Integer weightGrams) {}
}
