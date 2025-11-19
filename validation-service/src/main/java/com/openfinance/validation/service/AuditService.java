package com.openfinance.validation.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openfinance.validation.domain.AuditLog;
import com.openfinance.validation.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    /**
     * Registra um log de auditoria de forma assíncrona
     */
    @Async
    @Transactional
    public void logValidation(
        String validationId,
        String action,
        String ipAddress,
        String userAgent,
        Object requestBody,
        String responseStatus,
        String traceId
    ) {
        try {
            String requestBodyJson = requestBody != null
                ? objectMapper.writeValueAsString(requestBody)
                : null;

            AuditLog auditLog = AuditLog.builder()
                .validationId(validationId)
                .action(action)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .requestBody(requestBodyJson)
                .responseStatus(responseStatus)
                .traceId(traceId)
                .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log saved for validation: {}", validationId);

        } catch (JsonProcessingException e) {
            log.error("Error serializing request body for audit log", e);
        } catch (Exception e) {
            log.error("Error saving audit log", e);
        }
    }

    /**
     * Registra um log de auditoria simples
     */
    @Async
    @Transactional
    public void log(AuditLog auditLog) {
        try {
            auditLogRepository.save(auditLog);
            log.debug("Audit log saved: {}", auditLog.getValidationId());
        } catch (Exception e) {
            log.error("Error saving audit log", e);
        }
    }
}
