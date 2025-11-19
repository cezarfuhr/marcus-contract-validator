package com.openfinance.validation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resposta paginada de histórico de validações")
public class ValidationListResponse {

    @Schema(description = "Lista de validações")
    private List<ValidationSummary> content;

    @Schema(description = "Número da página atual", example = "0")
    private int page;

    @Schema(description = "Tamanho da página", example = "20")
    private int size;

    @JsonProperty("total_elements")
    @Schema(description = "Total de elementos", example = "150")
    private long totalElements;

    @JsonProperty("total_pages")
    @Schema(description = "Total de páginas", example = "8")
    private int totalPages;
}
