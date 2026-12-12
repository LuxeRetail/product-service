package com.luxeretail.shared.domain;

public enum CatalogStatus {
    DRAFT, ACTIVE, INACTIVE, ARCHIVED;

    public void requireTransitionTo(CatalogStatus next) {
        if (next == null) { throw new IllegalArgumentException("Status is required"); }
        boolean allowed = this == next || switch (this) {
            case DRAFT -> next == ACTIVE || next == ARCHIVED;
            case ACTIVE -> next == INACTIVE || next == ARCHIVED;
            case INACTIVE -> next == ACTIVE || next == ARCHIVED;
            case ARCHIVED -> false;
        };
        if (!allowed) { throw new IllegalStateException("Cannot transition from " + this + " to " + next); }
    }
}
