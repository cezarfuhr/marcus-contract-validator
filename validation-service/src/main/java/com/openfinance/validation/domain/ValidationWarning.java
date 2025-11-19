package com.openfinance.validation.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationWarning {

    private String field;
    private String message;
    private String code;

    public static ValidationWarning of(String field, String message) {
        return ValidationWarning.builder()
            .field(field)
            .message(message)
            .build();
    }
}
