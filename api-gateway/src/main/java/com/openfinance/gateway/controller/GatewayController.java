package com.openfinance.gateway.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GatewayController {

    private final WebClient webClient;

    @Value("${validation.service.url:http://localhost:8081}")
    private String validationServiceUrl;

    /**
     * Proxy para o endpoint de validação de contratos
     */
    @PostMapping("/contracts/validate")
    public ResponseEntity<String> validateContract(
        @RequestBody String requestBody,
        HttpServletRequest request
    ) {
        String traceId = getOrGenerateTraceId(request);
        String ipAddress = getClientIpAddress(request);

        log.info("Gateway: Proxying validation request - traceId: {}, ip: {}", traceId, ipAddress);

        try {
            String response = webClient
                .post()
                .uri(validationServiceUrl + "/api/v1/contracts/validate")
                .header("X-Trace-Id", traceId)
                .header("X-Forwarded-For", ipAddress)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .onStatus(
                    status -> status.isError(),
                    clientResponse -> clientResponse.bodyToMono(String.class)
                        .flatMap(errorBody -> Mono.error(new RuntimeException("Validation service error: " + errorBody)))
                )
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(10))
                .block();

            log.info("Gateway: Validation request completed - traceId: {}", traceId);

            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Trace-Id", traceId)
                .body(response);

        } catch (Exception e) {
            log.error("Gateway: Error proxying validation request - traceId: {}", traceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Trace-Id", traceId)
                .body("{\"error\":\"Gateway error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * Proxy para o endpoint de listagem de validações
     */
    @GetMapping("/contracts/validations")
    public ResponseEntity<String> getValidations(
        @RequestParam(required = false) String schemaType,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        HttpServletRequest request
    ) {
        String traceId = getOrGenerateTraceId(request);

        log.info("Gateway: Proxying validations list request - traceId: {}", traceId);

        try {
            String url = validationServiceUrl + "/api/v1/contracts/validations" +
                "?page=" + page + "&size=" + size +
                (schemaType != null ? "&schemaType=" + schemaType : "") +
                (status != null ? "&status=" + status : "");

            String response = webClient
                .get()
                .uri(url)
                .header("X-Trace-Id", traceId)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(10))
                .block();

            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Trace-Id", traceId)
                .body(response);

        } catch (Exception e) {
            log.error("Gateway: Error proxying validations list - traceId: {}", traceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"error\":\"Gateway error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * Proxy para o endpoint de listagem de schemas
     */
    @GetMapping("/contracts/schemas")
    public ResponseEntity<String> getSchemas(HttpServletRequest request) {
        String traceId = getOrGenerateTraceId(request);

        log.info("Gateway: Proxying schemas list request - traceId: {}", traceId);

        try {
            String response = webClient
                .get()
                .uri(validationServiceUrl + "/api/v1/contracts/schemas")
                .header("X-Trace-Id", traceId)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(10))
                .block();

            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Trace-Id", traceId)
                .body(response);

        } catch (Exception e) {
            log.error("Gateway: Error proxying schemas list - traceId: {}", traceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"error\":\"Gateway error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }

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

    private String getOrGenerateTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }
        return traceId;
    }
}
