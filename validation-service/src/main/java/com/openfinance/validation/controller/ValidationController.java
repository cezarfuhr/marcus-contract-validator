package com.openfinance.validation.controller;

import com.openfinance.validation.dto.ValidationListResponse;
import com.openfinance.validation.dto.ValidationRequest;
import com.openfinance.validation.dto.ValidationResponse;
import com.openfinance.validation.service.ContractValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
@Tag(name = "Contract Validation", description = "APIs para validação de contratos Open Finance")
public class ValidationController {

    private final ContractValidationService validationService;

    @PostMapping("/validate")
    @Operation(summary = "Validar contrato Open Finance",
               description = "Valida um contrato JSON contra schemas oficiais do Open Finance Brasil")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Validação executada com sucesso",
                     content = @Content(schema = @Schema(implementation = ValidationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Requisição inválida"),
        @ApiResponse(responseCode = "404", description = "Schema não encontrado"),
        @ApiResponse(responseCode = "429", description = "Rate limit excedido"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<ValidationResponse> validateContract(
        @Valid @RequestBody ValidationRequest request,
        HttpServletRequest httpRequest
    ) {
        String ipAddress = getClientIpAddress(httpRequest);
        String traceId = getOrGenerateTraceId(httpRequest);

        log.info("Received validation request - schemaType: {}, ip: {}, traceId: {}",
            request.getSchemaType(), ipAddress, traceId);

        ValidationResponse response = validationService.validate(request, ipAddress, traceId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/validations")
    @Operation(summary = "Consultar histórico de validações",
               description = "Retorna lista paginada de validações realizadas")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso",
                     content = @Content(schema = @Schema(implementation = ValidationListResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    })
    public ResponseEntity<ValidationListResponse> getValidations(
        @Parameter(description = "Filtrar por tipo de schema")
        @RequestParam(required = false) String schemaType,

        @Parameter(description = "Filtrar por status (VALID ou INVALID)")
        @RequestParam(required = false) String status,

        @Parameter(description = "Número da página (zero-based)")
        @RequestParam(defaultValue = "0") int page,

        @Parameter(description = "Tamanho da página")
        @RequestParam(defaultValue = "20") int size
    ) {
        log.info("Fetching validations - schemaType: {}, status: {}, page: {}, size: {}",
            schemaType, status, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        ValidationListResponse response = validationService.getValidations(schemaType, status, pageable);

        return ResponseEntity.ok(response);
    }

    /**
     * Obtém o IP real do cliente, considerando proxies
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    /**
     * Obtém ou gera um trace ID para correlação de logs
     */
    private String getOrGenerateTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }
        return traceId;
    }
}
