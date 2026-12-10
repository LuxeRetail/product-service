package com.luxeretail.category.infrastructure.configuration;

import com.luxeretail.category.application.port.inbound.CreateCategoryUseCase;
import com.luxeretail.category.application.port.outbound.CategoryRepository;
import com.luxeretail.category.application.service.CreateCategoryService;
import com.luxeretail.category.infrastructure.persistence.dynamodb.DynamoCategoryRepository;
import com.luxeretail.category.infrastructure.persistence.memory.InMemoryCategoryRepository;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@Configuration(proxyBeanMethods = false)
class CategoryConfiguration {
    @Bean
    @Profile("!dynamodb")
    CategoryRepository categoryRepository() {
        return new InMemoryCategoryRepository();
    }

    @Bean
    @Profile("dynamodb")
    DynamoDbClient categoryDynamoClient(
            @Value("${category.dynamodb.region}") String region,
            @Value("${category.dynamodb.local-endpoint}") String localEndpoint) {
        var client = DynamoDbClient.builder().region(Region.of(region))
                .overrideConfiguration(configuration -> configuration.apiCallTimeout(Duration.ofSeconds(5)));
        if (!localEndpoint.isBlank()) {
            client.endpointOverride(URI.create(localEndpoint))
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")));
        }
        return client.build();
    }

    @Bean
    @Profile("dynamodb")
    CategoryRepository dynamoCategoryRepository(DynamoDbClient categoryDynamoClient,
            @Value("${category.dynamodb.table-name}") String tableName) {
        return new DynamoCategoryRepository(categoryDynamoClient, tableName);
    }

    @Bean
    CreateCategoryUseCase createCategoryUseCase(CategoryRepository categories) {
        return new CreateCategoryService(categories, Clock.systemUTC());
    }
}
