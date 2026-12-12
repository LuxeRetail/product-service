package com.luxeretail.product.application.port.inbound;
import java.util.Optional;
public interface GetSellableSkuUseCase {
    Optional<Result> execute(String sku);
    record Result(String sku, String productId, String productName, String variantName, long unitPriceMinor, String currency) {}
}
