package com.luxeretail.shared.application;

public final class CatalogNotFoundException extends RuntimeException {
    public CatalogNotFoundException(String message) { super(message); }
}
