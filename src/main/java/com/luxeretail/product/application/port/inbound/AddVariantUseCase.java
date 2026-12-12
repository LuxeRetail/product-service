package com.luxeretail.product.application.port.inbound;
import java.util.Map;
public interface AddVariantUseCase {
    void execute(String productId, Command command);
    record Command(String sku, String variantName, Map<String, String> optionValues, Long unitPriceMinor, String currency, Integer weightGrams) {}
}
