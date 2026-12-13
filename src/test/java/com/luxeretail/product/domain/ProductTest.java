package com.luxeretail.product.domain;

import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.product.domain.valueobject.*;
import com.luxeretail.shared.domain.CatalogStatus;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductTest {
    private final Instant at = Instant.parse("2026-12-12T00:00:00Z");
    private final Sku sku = new Sku("HEADPHONE-BLACK");
    private Product draft() {
        return Product.createDraft(new ProductId("product-1"), new CategoryId("category-1"),
                "Headphones", "headphones", null, null, null, new EmployeeId("EMP-1"), at);
    }
    private Product withVariant() {
        return draft().addVariant(sku, "Black", Map.of("color", "Black"),
                new Money(4999, Currency.getInstance("USD")), at.plusSeconds(1));
    }
    private Product published() {
        return withVariant().changeVariantStatus(sku, CatalogStatus.ACTIVE, at.plusSeconds(2))
                .transitionTo(CatalogStatus.ACTIVE, at.plusSeconds(3));
    }
    @Test void cannotPublishWithoutActiveVariant() {
        assertThrows(IllegalStateException.class, () -> draft().transitionTo(CatalogStatus.ACTIVE, at));
        assertThrows(IllegalStateException.class, () -> withVariant().transitionTo(CatalogStatus.ACTIVE, at.plusSeconds(2)));
    }
    @Test void cannotRetireLastActiveVariantOfPublishedProduct() {
        assertThrows(IllegalStateException.class, () -> published().changeVariantStatus(sku, CatalogStatus.ARCHIVED, at.plusSeconds(4)));
        assertTrue(published().isSellable(sku));
    }
    @Test void deactivationAllowsVariantRetirement() {
        var product = published().transitionTo(CatalogStatus.INACTIVE, at.plusSeconds(4))
                .changeVariantStatus(sku, CatalogStatus.ARCHIVED, at.plusSeconds(5));
        assertFalse(product.isSellable(sku));
        assertThrows(IllegalStateException.class, () -> product.changeVariantStatus(sku, CatalogStatus.ACTIVE, at.plusSeconds(6)));
    }
    @Test void archivalIsTerminalAndBlocksEdits() {
        var product = withVariant().transitionTo(CatalogStatus.ARCHIVED, at.plusSeconds(2));
        assertThrows(IllegalStateException.class, () -> product.transitionTo(CatalogStatus.ACTIVE, at.plusSeconds(3)));
        assertThrows(IllegalStateException.class, () -> product.changeVariantPrice(sku, new Money(1, Currency.getInstance("USD")), at.plusSeconds(3)));
        assertSame(product, product.transitionTo(CatalogStatus.ARCHIVED, at.plusSeconds(3)));
    }
    @Test void creatorAndCreationTimeSurviveEditing() {
        var product = draft().revise(new CategoryId("category-2"), "New name", "new-name", "Text", "Brand", "https://example.com/image.jpg", at.plusSeconds(1));
        assertEquals(new EmployeeId("EMP-1"), product.createdByEmployeeId());
        assertEquals(at, product.createdAt());
        assertEquals(at.plusSeconds(1), product.updatedAt());
        assertEquals("https://example.com/image.jpg", product.imageUrl());
        assertEquals(product.imageUrl(), product.addVariant(sku, "Black", Map.of(),
                new Money(4999, Currency.getInstance("USD")), at.plusSeconds(2)).imageUrl());
    }
    @Test void duplicateSkuAndBackwardTimeAreRejected() {
        assertThrows(IllegalStateException.class, () -> withVariant().addVariant(sku, "Duplicate", Map.of(), new Money(1, Currency.getInstance("USD")), at.plusSeconds(2)));
        assertThrows(IllegalArgumentException.class, () -> withVariant().revise(new CategoryId("category-1"), "Name", "name", null, null, null, at));
    }
    @Test void priceUsesNonnegativeIntegerMinorUnits() {
        assertThrows(IllegalArgumentException.class, () -> new Money(-1, Currency.getInstance("USD")));
        var product = withVariant().changeVariantPrice(sku, new Money(6500, Currency.getInstance("LKR")), at.plusSeconds(2));
        assertEquals(6500, product.variants().get(sku).unitPrice().minorUnits());
        assertEquals("LKR", product.variants().get(sku).unitPrice().currency().getCurrencyCode());
    }
    @Test void invalidOptionsProduceValidationError() {
        var options = new HashMap<String, String>();
        options.put("color", null);
        assertThrows(IllegalArgumentException.class, () -> draft().addVariant(sku, "Black", options, new Money(1, Currency.getInstance("USD")), at));
    }
}
