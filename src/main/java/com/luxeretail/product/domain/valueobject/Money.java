package com.luxeretail.product.domain.valueobject;

import java.util.Currency;
import java.util.Objects;

public record Money(long minorUnits, Currency currency) {
    public Money {
        Objects.requireNonNull(currency, "Currency");
        if (minorUnits < 0) {
            throw new IllegalArgumentException("Price must be nonnegative");
        }
    }
}
