package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.EditVariantUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.Map;
@RestController
class EditVariantController {
    private final EditVariantUseCase edit;
    EditVariantController(EditVariantUseCase edit) { this.edit = edit; }
    @PutMapping("/api/products/{id}/variants/{sku}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void execute(@PathVariable String id, @PathVariable String sku, @RequestBody Request request) {
        edit.execute(id, sku, new EditVariantUseCase.Command(request.variantName(), request.optionValues(), request.weightGrams()));
    }
    record Request(String variantName, Map<String,String> optionValues, Integer weightGrams) {}
}
