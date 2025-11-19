package com.openfinance.validation.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationError {

    private String field;
    private String message;
    private String actualValue;
    private String expectedType;
    private String code;

    public static ValidationError of(String field, String message) {
        return ValidationError.builder()
            .field(field)
            .message(message)
            .build();
    }

    public static ValidationError of(String field, String message, String actualValue, String expectedType) {
        return ValidationError.builder()
            .field(field)
            .message(message)
            .actualValue(actualValue)
            .expectedType(expectedType)
            .build();
    }
}
