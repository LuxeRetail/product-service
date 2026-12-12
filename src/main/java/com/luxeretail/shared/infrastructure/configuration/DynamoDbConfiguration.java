package com.luxeretail.shared.infrastructure.configuration;

import java.net.URI;
import java.time.Duration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@Configuration(proxyBeanMethods = false)
class DynamoDbConfiguration {
    @Bean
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

}
