package com.luxeretail.category.domain;

import com.luxeretail.category.domain.valueobject.CategoryId;
import com.luxeretail.shared.domain.CatalogStatus;
import com.luxeretail.shared.domain.valueobject.EmployeeId;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {
    private final Instant at = Instant.parse("2026-12-12T00:00:00Z");
    private Category draft() {
        return Category.createDraft(new CategoryId("category-1"), null, "Electronics", "electronics", at, new EmployeeId("EMP-1"));
    }
    @Test void cannotBeItsOwnParent() {
        assertThrows(IllegalArgumentException.class, () -> draft().moveUnder(new CategoryId("category-1"), at));
    }
    @Test void creatorAndCreationTimeRemainStable() {
        var category = draft().revise("Audio", "audio", at.plusSeconds(1));
        assertEquals(new EmployeeId("EMP-1"), category.createdByEmployeeId());
        assertEquals(at, category.createdAt());
    }
    @Test void lifecycleHasTerminalArchival() {
        var active = draft().transitionTo(CatalogStatus.ACTIVE, at.plusSeconds(1));
        var inactive = active.transitionTo(CatalogStatus.INACTIVE, at.plusSeconds(2));
        var archived = inactive.transitionTo(CatalogStatus.ARCHIVED, at.plusSeconds(3));
        assertThrows(IllegalStateException.class, () -> archived.transitionTo(CatalogStatus.ACTIVE, at.plusSeconds(4)));
        assertThrows(IllegalStateException.class, () -> archived.revise("Name", "name", at.plusSeconds(4)));
        assertSame(archived, archived.transitionTo(CatalogStatus.ARCHIVED, at.plusSeconds(4)));
    }
    @Test void draftCannotSkipToInactive() {
        assertThrows(IllegalStateException.class, () -> draft().transitionTo(CatalogStatus.INACTIVE, at));
    }
}
