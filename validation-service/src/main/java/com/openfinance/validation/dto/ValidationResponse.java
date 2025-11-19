package com.openfinance.validation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resposta da validação de contrato")
public class ValidationResponse {

    @JsonProperty("validation_id")
    @Schema(description = "Identificador único da validação", example = "VAL-2025-001")
    private String validationId;

    @JsonProperty("schema_type")
    @Schema(description = "Tipo de schema validado", example = "PIX_PAYMENT_V2")
    private String schemaType;

    @Schema(description = "Status da validação", allowableValues = {"VALID", "INVALID"})
    private String status;

    @Schema(description = "Data e hora da validação")
    private Instant timestamp;

    @Schema(description = "Detalhes da validação")
    private ValidationDetails details;

    @JsonProperty("validation_time_ms")
    @Schema(description = "Tempo de validação em milissegundos", example = "150")
    private Long validationTimeMs;
}
