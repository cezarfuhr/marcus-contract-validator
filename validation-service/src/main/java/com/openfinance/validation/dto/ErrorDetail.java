package com.openfinance.validation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Detalhe de erro de validação")
public class ErrorDetail {

    @Schema(description = "Campo que contém o erro", example = "data.amount")
    private String field;

    @Schema(description = "Mensagem de erro", example = "must be a positive decimal with 2 decimal places")
    private String error;

    @JsonProperty("actual_value")
    @Schema(description = "Valor atual do campo", example = "100")
    private String actualValue;

    @JsonProperty("expected_type")
    @Schema(description = "Tipo esperado", example = "string (pattern: ^\\\\d+\\\\.\\\\d{2}$)")
    private String expectedType;
}
