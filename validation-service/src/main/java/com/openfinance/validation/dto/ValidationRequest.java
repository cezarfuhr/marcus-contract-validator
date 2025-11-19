package com.openfinance.validation.dto;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requisição de validação de contrato Open Finance")
public class ValidationRequest {

    @NotBlank(message = "Schema type is required")
    @Schema(description = "Tipo de schema Open Finance",
            example = "PIX_PAYMENT_V2",
            allowableValues = {"PIX_PAYMENT_V2", "ACCOUNT_V2", "CREDIT_CARD_V2", "PAYMENT_V2"})
    private String schemaType;

    @NotNull(message = "Contract is required")
    @Schema(description = "Contrato JSON a ser validado")
    private JsonNode contract;
}
