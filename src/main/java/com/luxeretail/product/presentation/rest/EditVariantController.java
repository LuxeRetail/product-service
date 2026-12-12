package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.EditVariantUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.Map;
@RestController
class EditVariantController {
    private final EditVariantUseCase edit;
    EditVariantController(EditVariantUseCase edit) { this.edit = edit; }
    @PutMapping("/api/products/{id}/variants/{sku}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable @NotBlank String id, @PathVariable @NotBlank String sku, @Valid @RequestBody Request request) {
        edit.execute(id, sku, new EditVariantUseCase.Command(request.variantName(), request.optionValues(), request.weightGrams()));
    }
    record Request(
            @Pattern(regexp="(?s).*\\S.*") String variantName,
            Map<@NotBlank String, @NotBlank String> optionValues,
            @PositiveOrZero Integer weightGrams) {}
}
