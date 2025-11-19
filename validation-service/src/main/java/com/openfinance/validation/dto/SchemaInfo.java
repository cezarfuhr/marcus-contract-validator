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
@Schema(description = "Informações sobre um schema Open Finance")
public class SchemaInfo {

    @Schema(description = "Tipo do schema", example = "PIX_PAYMENT_V2")
    private String type;

    @Schema(description = "Versão do schema", example = "2.1.0")
    private String version;

    @Schema(description = "Descrição do schema", example = "Iniciação de pagamento Pix")
    private String description;

    @JsonProperty("spec_url")
    @Schema(description = "URL da especificação oficial",
            example = "https://openfinance-brasil.github.io/areadesenvolvedor/#pix")
    private String specUrl;
}
