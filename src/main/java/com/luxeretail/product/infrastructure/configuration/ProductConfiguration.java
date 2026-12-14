package com.luxeretail.product.infrastructure.configuration;
import com.luxeretail.product.application.port.inbound.CreateProductUseCase;
import com.luxeretail.product.application.port.outbound.*;
import com.luxeretail.product.application.service.CreateProductService;
import com.luxeretail.product.infrastructure.persistence.dynamodb.DynamoProductRepository;
import com.luxeretail.product.infrastructure.category.CategoryCatalogAdapter;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
@Configuration(proxyBeanMethods=false)









class ProductConfiguration {
    @Bean
    com.luxeretail.product.application.port.inbound.GetSellableSkuUseCase sellableSku(ProductRepository products, CategoryCatalog categories) {
        return new com.luxeretail.product.application.service.GetSellableSkuService(products, categories);
    }

    @Bean
    com.luxeretail.product.application.port.inbound.BrowseProductsUseCase browseProducts(ProductRepository products, CategoryCatalog categories) {
        return new com.luxeretail.product.application.service.BrowseProductsService(products, categories);
    }

    @Bean
    com.luxeretail.product.application.port.inbound.ChangeProductStatusUseCase productStatus(ProductRepository products, CategoryCatalog categories) {
        return new com.luxeretail.product.application.service.ChangeProductStatusService(products, categories, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.product.application.port.inbound.ChangeVariantStatusUseCase variantStatus(ProductRepository products) {
        return new com.luxeretail.product.application.service.ChangeVariantStatusService(products, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.product.application.port.inbound.SetVariantPriceUseCase variantPrice(ProductRepository products) {
        return new com.luxeretail.product.application.service.SetVariantPriceService(products, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.product.application.port.inbound.EditVariantUseCase editVariant(ProductRepository products) {
        return new com.luxeretail.product.application.service.EditVariantService(products, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.product.application.port.inbound.AddVariantUseCase addVariant(ProductRepository products) {
        return new com.luxeretail.product.application.service.AddVariantService(products, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.product.application.port.inbound.EditProductUseCase editProduct(ProductRepository products, CategoryCatalog categories) {
        return new com.luxeretail.product.application.service.EditProductService(products, categories, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.product.application.port.inbound.GetProductUseCase getProduct(ProductRepository products) {
        return new com.luxeretail.product.application.service.GetProductService(products);
    }

    @Bean
    ProductRepository products(DynamoDbClient client,
            @Value("${product.dynamodb.table-name:products}") String productsTable,
            @Value("${product.dynamodb.variant-table-name:product_variants}") String variantsTable) {
        return new DynamoProductRepository(client, productsTable, variantsTable);
    }
    @Bean
    CategoryCatalog productCategories(CategoryRepository categories) { return new CategoryCatalogAdapter(categories); }
    @Bean
    com.luxeretail.product.application.port.inbound.DeleteProductUseCase deleteProduct(ProductRepository products) {
        return new com.luxeretail.product.application.service.DeleteProductService(products, Clock.systemUTC());
    }
    @Bean
    com.luxeretail.category.application.port.outbound.CategoryUsage categoryUsage(ProductRepository products) {
        return products::existsInCategory;
    }
    @Bean
    CreateProductUseCase createProduct(ProductRepository products, CategoryCatalog categories, com.luxeretail.shared.application.EmployeeDirectory employees) {
        return new CreateProductService(products, categories, Clock.systemUTC(), employees);
    }
}
