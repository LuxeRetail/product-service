package com.luxeretail.shared.application;

public final class ConcurrentCatalogChangeException extends RuntimeException {
    public ConcurrentCatalogChangeException(Throwable cause) { super("Catalog changed concurrently. Reload and retry.", cause); }
}
