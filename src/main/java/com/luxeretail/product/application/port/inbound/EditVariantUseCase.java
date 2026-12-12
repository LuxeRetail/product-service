package com.luxeretail.product.application.port.inbound;
import java.util.Map;
public interface EditVariantUseCase {
    void execute(String productId, String sku, Command command);
    record Command(String variantName, Map<String, String> optionValues, Integer weightGrams) {}
}
