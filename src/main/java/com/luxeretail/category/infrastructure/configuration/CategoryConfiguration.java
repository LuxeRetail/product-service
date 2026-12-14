package com.luxeretail.category.infrastructure.configuration;

import com.luxeretail.category.application.port.inbound.CreateCategoryUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.application.service.CreateCategoryService;
import com.luxeretail.category.infrastructure.persistence.dynamodb.DynamoCategoryRepository;
import com.luxeretail.category.application.port.inbound.GetCategoryUseCase;
import com.luxeretail.category.application.service.GetCategoryService;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@Configuration(proxyBeanMethods = false)




class CategoryConfiguration {
    @Bean
    com.luxeretail.category.application.port.inbound.BrowseCategoriesUseCase browseCategories(CategoryRepository categories) {
        return new com.luxeretail.category.application.service.BrowseCategoriesService(categories);
    }

    @Bean
    com.luxeretail.category.application.port.inbound.ChangeCategoryStatusUseCase categoryStatus(CategoryRepository categories) {
        return new com.luxeretail.category.application.service.ChangeCategoryStatusService(categories, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.category.application.port.inbound.MoveCategoryUseCase moveCategory(CategoryRepository categories) {
        return new com.luxeretail.category.application.service.MoveCategoryService(categories, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.category.application.port.inbound.EditCategoryUseCase editCategory(CategoryRepository categories) {
        return new com.luxeretail.category.application.service.EditCategoryService(categories, Clock.systemUTC());
    }

    @Bean
    com.luxeretail.category.application.port.inbound.DeleteCategoryUseCase deleteCategory(CategoryRepository categories,
            com.luxeretail.category.application.port.outbound.CategoryUsage usage) {
        return new com.luxeretail.category.application.service.DeleteCategoryService(categories, usage);
    }

    @Bean
    GetCategoryUseCase getCategoryUseCase(CategoryRepository categories) {
        return new GetCategoryService(categories);
    }

    @Bean
    CategoryRepository dynamoCategoryRepository(DynamoDbClient categoryDynamoClient,
            @Value("${category.dynamodb.table-name}") String tableName) {
        return new DynamoCategoryRepository(categoryDynamoClient, tableName);
    }

    @Bean
    CreateCategoryUseCase createCategoryUseCase(CategoryRepository categories, com.luxeretail.shared.application.EmployeeDirectory employees) {
        return new CreateCategoryService(categories, Clock.systemUTC(), employees);
    }
}
