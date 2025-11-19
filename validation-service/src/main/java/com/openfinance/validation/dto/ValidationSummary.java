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
@Schema(description = "Resumo de uma validação")
public class ValidationSummary {

    @JsonProperty("validation_id")
    @Schema(description = "ID da validação", example = "VAL-2025-002")
    private String validationId;

    @JsonProperty("schema_type")
    @Schema(description = "Tipo de schema", example = "PIX_PAYMENT_V2")
    private String schemaType;

    @Schema(description = "Status da validação", example = "INVALID")
    private String status;

    @Schema(description = "Timestamp da validação")
    private Instant timestamp;

    @JsonProperty("error_count")
    @Schema(description = "Quantidade de erros", example = "1")
    private Integer errorCount;

    @JsonProperty("warning_count")
    @Schema(description = "Quantidade de avisos", example = "1")
    private Integer warningCount;
}
