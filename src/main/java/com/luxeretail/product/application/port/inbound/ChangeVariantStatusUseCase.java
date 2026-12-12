package com.luxeretail.product.application.port.inbound;
public interface ChangeVariantStatusUseCase { void execute(String productId, String sku, String status); }
