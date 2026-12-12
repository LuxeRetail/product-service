package com.luxeretail.product.application.port.inbound;
public interface SetVariantPriceUseCase { void execute(String productId, String sku, Long unitPriceMinor, String currency); }
