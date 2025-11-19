package com.openfinance.validation.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openfinance.validation.domain.Validation;
import com.openfinance.validation.domain.ValidationError;
import com.openfinance.validation.domain.ValidationResult;
import com.openfinance.validation.domain.ValidationWarning;
import com.openfinance.validation.dto.*;
import com.openfinance.validation.repository.ValidationRepository;
import com.openfinance.validation.validator.JsonSchemaValidator;
import com.openfinance.validation.validator.OpenFinanceValidator;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ContractValidationService {

    private final SchemaRegistryService schemaRegistryService;
    private final JsonSchemaValidator jsonSchemaValidator;
    private final OpenFinanceValidator openFinanceValidator;
    private final ValidationRepository validationRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    // Métricas
    private final Counter validationsTotal;
    private final Counter validationsValid;
    private final Counter validationsInvalid;
    private final Timer validationDuration;
    private final Counter cacheHits;
    private final Counter cacheMisses;

    public ContractValidationService(
        SchemaRegistryService schemaRegistryService,
        JsonSchemaValidator jsonSchemaValidator,
        OpenFinanceValidator openFinanceValidator,
        ValidationRepository validationRepository,
        AuditService auditService,
        ObjectMapper objectMapper,
        MeterRegistry meterRegistry
    ) {
        this.schemaRegistryService = schemaRegistryService;
        this.jsonSchemaValidator = jsonSchemaValidator;
        this.openFinanceValidator = openFinanceValidator;
        this.validationRepository = validationRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;

        // Inicializar métricas
        this.validationsTotal = Counter.builder("validations.total")
            .description("Total number of validations")
            .tag("service", "validation-service")
            .register(meterRegistry);

        this.validationsValid = Counter.builder("validations.valid")
            .description("Number of valid validations")
            .register(meterRegistry);

        this.validationsInvalid = Counter.builder("validations.invalid")
            .description("Number of invalid validations")
            .register(meterRegistry);

        this.validationDuration = Timer.builder("validation.duration")
            .description("Validation duration in milliseconds")
            .publishPercentiles(0.5, 0.95, 0.99)
            .register(meterRegistry);

        this.cacheHits = Counter.builder("cache.hits")
            .description("Schema cache hits")
            .register(meterRegistry);

        this.cacheMisses = Counter.builder("cache.misses")
            .description("Schema cache misses")
            .register(meterRegistry);
    }

    /**
     * Valida um contrato contra um schema Open Finance
     */
    @Transactional
    public ValidationResponse validate(ValidationRequest request, String ipAddress, String traceId) {
        Instant startTime = Instant.now();
        String validationId = generateValidationId();

        log.info("Starting validation - validationId: {}, schemaType: {}, traceId: {}",
            validationId, request.getSchemaType(), traceId);

        try {
            // 1. Obter schema (pode vir do cache)
            boolean cacheHit = false; // Simplificado - em produção verificaria se veio do cache
            String schema = schemaRegistryService.getSchema(request.getSchemaType());

            // 2. Validação JSON Schema
            ValidationResult schemaValidationResult = jsonSchemaValidator.validate(schema, request.getContract());

            // 3. Validação específica Open Finance
            List<ValidationError> businessErrors = new ArrayList<>();
            if ("PIX_PAYMENT_V2".equals(request.getSchemaType())) {
                businessErrors = openFinanceValidator.validatePixPaymentV2(request.getContract());
            } else if ("ACCOUNT_V2".equals(request.getSchemaType())) {
                businessErrors = openFinanceValidator.validateAccountV2(request.getContract());
            }

            // 4. Combinar erros
            List<ValidationError> allErrors = new ArrayList<>(schemaValidationResult.getErrors());
            allErrors.addAll(businessErrors);

            // 5. Gerar warnings
            List<ValidationWarning> warnings = openFinanceValidator.generateWarnings(
                request.getSchemaType(),
                request.getContract()
            );

            // 6. Determinar status
            String status = allErrors.isEmpty() ? "VALID" : "INVALID";
            boolean isValid = allErrors.isEmpty();

            // 7. Calcular tempo
            long validationTimeMs = Duration.between(startTime, Instant.now()).toMillis();

            // 8. Persistir validação
            Validation validation = persistValidation(
                validationId,
                request.getSchemaType(),
                status,
                allErrors,
                warnings,
                schemaValidationResult.getFieldsValidated(),
                validationTimeMs,
                ipAddress,
                cacheHit
            );

            // 9. Registrar auditoria
            auditService.logValidation(
                validationId,
                "CONTRACT_VALIDATION",
                ipAddress,
                null,
                request,
                status,
                traceId
            );

            // 10. Atualizar métricas
            updateMetrics(status, validationTimeMs, cacheHit);

            // 11. Construir resposta
            ValidationResponse response = buildResponse(
                validationId,
                request.getSchemaType(),
                status,
                allErrors,
                warnings,
                schemaValidationResult.getFieldsValidated(),
                validationTimeMs,
                cacheHit
            );

            log.info("Validation completed - validationId: {}, status: {}, duration: {}ms",
                validationId, status, validationTimeMs);

            return response;

        } catch (Exception e) {
            log.error("Error during validation - validationId: {}", validationId, e);
            throw new RuntimeException("Validation failed: " + e.getMessage(), e);
        }
    }

    /**
     * Consulta histórico de validações
     */
    public ValidationListResponse getValidations(
        String schemaType,
        String status,
        Pageable pageable
    ) {
        Page<Validation> validationsPage;

        if (schemaType != null && status != null) {
            validationsPage = validationRepository.findBySchemaTypeAndStatus(schemaType, status, pageable);
        } else if (schemaType != null) {
            validationsPage = validationRepository.findBySchemaType(schemaType, pageable);
        } else if (status != null) {
            validationsPage = validationRepository.findByStatus(status, pageable);
        } else {
            validationsPage = validationRepository.findAll(pageable);
        }

        List<ValidationSummary> summaries = validationsPage.getContent().stream()
            .map(this::toValidationSummary)
            .collect(Collectors.toList());

        return ValidationListResponse.builder()
            .content(summaries)
            .page(validationsPage.getNumber())
            .size(validationsPage.getSize())
            .totalElements(validationsPage.getTotalElements())
            .totalPages(validationsPage.getTotalPages())
            .build();
    }

    private String generateValidationId() {
        return "VAL-" + Instant.now().toEpochMilli() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private Validation persistValidation(
        String validationId,
        String schemaType,
        String status,
        List<ValidationError> errors,
        List<ValidationWarning> warnings,
        int fieldsValidated,
        long validationTimeMs,
        String ipAddress,
        boolean cacheHit
    ) {
        try {
            Validation validation = Validation.builder()
                .validationId(validationId)
                .schemaType(schemaType)
                .status(status)
                .errorCount(errors.size())
                .warningCount(warnings.size())
                .fieldsValidated(fieldsValidated)
                .validationTimeMs(validationTimeMs)
                .ipAddress(ipAddress)
                .cacheHit(cacheHit)
                .errors(errors.isEmpty() ? null : objectMapper.writeValueAsString(errors))
                .warnings(warnings.isEmpty() ? null : objectMapper.writeValueAsString(warnings))
                .build();

            return validationRepository.save(validation);
        } catch (JsonProcessingException e) {
            log.error("Error serializing errors/warnings", e);
            throw new RuntimeException("Error persisting validation", e);
        }
    }

    private ValidationResponse buildResponse(
        String validationId,
        String schemaType,
        String status,
        List<ValidationError> errors,
        List<ValidationWarning> warnings,
        int fieldsValidated,
        long validationTimeMs,
        boolean cacheHit
    ) {
        List<ErrorDetail> errorDetails = errors.stream()
            .map(e -> ErrorDetail.builder()
                .field(e.getField())
                .error(e.getMessage())
                .actualValue(e.getActualValue())
                .expectedType(e.getExpectedType())
                .build())
            .collect(Collectors.toList());

        List<WarningDetail> warningDetails = warnings.stream()
            .map(w -> WarningDetail.builder()
                .field(w.getField())
                .message(w.getMessage())
                .build())
            .collect(Collectors.toList());

        return ValidationResponse.builder()
            .validationId(validationId)
            .schemaType(schemaType)
            .status(status)
            .timestamp(Instant.now())
            .validationTimeMs(validationTimeMs)
            .details(ValidationDetails.builder()
                .errors(errorDetails)
                .warnings(warningDetails)
                .fieldsValidated(fieldsValidated)
                .cacheHit(cacheHit)
                .build())
            .build();
    }

    private ValidationSummary toValidationSummary(Validation validation) {
        return ValidationSummary.builder()
            .validationId(validation.getValidationId())
            .schemaType(validation.getSchemaType())
            .status(validation.getStatus())
            .timestamp(validation.getTimestamp())
            .errorCount(validation.getErrorCount())
            .warningCount(validation.getWarningCount())
            .build();
    }

    private void updateMetrics(String status, long validationTimeMs, boolean cacheHit) {
        validationsTotal.increment();

        if ("VALID".equals(status)) {
            validationsValid.increment();
        } else {
            validationsInvalid.increment();
        }

        validationDuration.record(Duration.ofMillis(validationTimeMs));

        if (cacheHit) {
            cacheHits.increment();
        } else {
            cacheMisses.increment();
        }
    }
}
