package com.luxeretail.product.application.port.inbound;
import com.luxeretail.product.domain.Product;
public interface GetProductUseCase { Product execute(String id); }
