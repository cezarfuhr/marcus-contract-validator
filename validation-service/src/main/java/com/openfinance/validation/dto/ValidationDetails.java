package com.openfinance.validation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Detalhes da validação")
public class ValidationDetails {

    @Builder.Default
    @Schema(description = "Lista de erros encontrados")
    private List<ErrorDetail> errors = new ArrayList<>();

    @Builder.Default
    @Schema(description = "Lista de avisos")
    private List<WarningDetail> warnings = new ArrayList<>();

    @JsonProperty("fields_validated")
    @Schema(description = "Número de campos validados", example = "15")
    private Integer fieldsValidated;

    @JsonProperty("cache_hit")
    @Schema(description = "Indica se o schema foi obtido do cache", example = "true")
    private Boolean cacheHit;
}
