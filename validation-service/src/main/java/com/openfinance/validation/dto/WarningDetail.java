package com.openfinance.validation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Detalhe de aviso de validação")
public class WarningDetail {

    @Schema(description = "Campo que gerou o aviso", example = "data.localInstrument")
    private String field;

    @Schema(description = "Mensagem de aviso", example = "optional field not provided")
    private String message;
}
