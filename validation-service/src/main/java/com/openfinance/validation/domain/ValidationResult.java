package com.openfinance.validation.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {

    private boolean valid;

    @Builder.Default
    private List<ValidationError> errors = new ArrayList<>();

    @Builder.Default
    private List<ValidationWarning> warnings = new ArrayList<>();

    private int fieldsValidated;

    public static ValidationResult valid() {
        return ValidationResult.builder()
            .valid(true)
            .errors(new ArrayList<>())
            .warnings(new ArrayList<>())
            .build();
    }

    public static ValidationResult invalid(List<ValidationError> errors) {
        return ValidationResult.builder()
            .valid(false)
            .errors(errors)
            .warnings(new ArrayList<>())
            .build();
    }

    public static ValidationResult invalidWithWarnings(List<ValidationError> errors, List<ValidationWarning> warnings) {
        return ValidationResult.builder()
            .valid(false)
            .errors(errors)
            .warnings(warnings)
            .build();
    }

    public boolean isValid() {
        return valid && (errors == null || errors.isEmpty());
    }
}
