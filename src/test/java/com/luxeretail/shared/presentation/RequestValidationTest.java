package com.luxeretail.shared.presentation;

import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class RequestValidationTest {
    private static LocalValidatorFactoryBean validator;
    @BeforeAll static void startValidator() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
    }
    @AfterAll static void closeValidator() { validator.close(); }

    record Case(String feature, String controller, String method, String path, String body) {}
    static Stream<Case> invalidRequests() {
        String categories = "/api/products/categories";
        String product = "/api/products/missing";
        String variant = product + "/variants/SKU";
        return Stream.of(
                new Case("category", "CreateCategoryController", "POST", categories, "{}"),
                new Case("category", "EditCategoryController", "PUT", categories + "/missing", "{}"),
                new Case("category", "MoveCategoryController", "PUT", categories + "/missing/parent", "{\"parentCategoryId\":\" \"}"),
                new Case("category", "CategoryStatusController", "PUT", categories + "/missing/status", "{\"status\":\"INVALID\"}"),
                new Case("product", "CreateProductController", "POST", "/api/products", "{}"),
                new Case("product", "EditProductController", "PUT", product, "{}"),
                new Case("product", "AddVariantController", "POST", product + "/variants", "{\"sku\":\"SKU\",\"unitPriceMinor\":-1,\"currency\":\"usd\",\"weightGrams\":-1,\"optionValues\":{\"color\":null}}"),
                new Case("product", "EditVariantController", "PUT", variant, "{\"weightGrams\":-1}"),
                new Case("product", "VariantPriceController", "PUT", variant + "/price", "{}"),
                new Case("product", "VariantStatusController", "PUT", variant + "/status", "{}"),
                new Case("product", "ProductStatusController", "PUT", product + "/status", "{\"status\":\"invalid\"}"),
                new Case("category", "BrowseCategoriesController", "GET", categories + "?limit=0", null),
                new Case("product", "BrowseProductsController", "GET", "/api/products?limit=101", null),
                new Case("product", "BrowseProductsController", "GET", "/api/products?status=INVALID", null),
                new Case("category", "CreateCategoryController", "POST", categories, "{"));
    }

    @ParameterizedTest @MethodSource("invalidRequests")
    void invalidRequestsNeverReachApplication(Case sample) throws Exception {
        var type = Class.forName("com.luxeretail." + sample.feature() + ".presentation.rest." + sample.controller());
        var constructor = type.getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        var portType = constructor.getParameterTypes()[0];
        var port = Proxy.newProxyInstance(portType.getClassLoader(), new Class<?>[] {portType}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) { return "Unused application port"; }
            throw new AssertionError("Invalid request reached application: " + method.getName());
        });
        var mvc = MockMvcBuilders.standaloneSetup(constructor.newInstance(port))
                .setValidator(validator).setControllerAdvice(new CatalogExceptionHandler()).build();
        var request = request(org.springframework.http.HttpMethod.valueOf(sample.method()), sample.path());
        if (sample.body() != null) { request.contentType(MediaType.APPLICATION_JSON).content(sample.body()); }
        var response = mvc.perform(request).andReturn().getResponse();
        assertEquals(400, response.getStatus(), response.getContentAsString());
        assertTrue(response.getContentAsString().contains("detail"));
        if (sample.body() != null && !sample.body().equals("{")) {
            assertTrue(response.getContentAsString().contains("errors"), response.getContentAsString());
        }
    }
}
