package com.luxeretail.shared.domain.valueobject;

public record EmployeeId(String value) {
    public EmployeeId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Employee ID is required");
        }
    }
}
