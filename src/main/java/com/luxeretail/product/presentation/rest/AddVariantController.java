package com.luxeretail.product.presentation.rest;
import com.luxeretail.product.application.port.inbound.AddVariantUseCase;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.Map;
@RestController
class AddVariantController {
    private final AddVariantUseCase add;
    AddVariantController(AddVariantUseCase add) { this.add = add; }
    @PostMapping("/api/products/{id}/variants")
    @ResponseStatus(HttpStatus.CREATED)
    void execute(@PathVariable String id, @RequestBody Request request) {
        add.execute(id, new AddVariantUseCase.Command(request.sku(), request.variantName(), request.optionValues(),
                request.unitPriceMinor(), request.currency(), request.weightGrams()));
    }
    record Request(String sku, String variantName, Map<String,String> optionValues, Long unitPriceMinor, String currency, Integer weightGrams) {}
}
