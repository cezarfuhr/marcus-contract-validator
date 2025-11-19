package com.openfinance.validation.service;

import com.openfinance.validation.dto.SchemaInfo;
import com.openfinance.validation.exception.SchemaNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchemaRegistryService {

    private static final Map<String, SchemaMetadata> SCHEMA_REGISTRY = Map.of(
        "PIX_PAYMENT_V2", new SchemaMetadata(
            "PIX_PAYMENT_V2",
            "2.1.0",
            "Iniciação de pagamento Pix",
            "https://openfinance-brasil.github.io/areadesenvolvedor/#pix",
            "schemas/pix_payment_v2.json"
        ),
        "ACCOUNT_V2", new SchemaMetadata(
            "ACCOUNT_V2",
            "2.0.0",
            "Consulta de contas bancárias",
            "https://openfinance-brasil.github.io/areadesenvolvedor/#contas",
            "schemas/account_v2.json"
        ),
        "CREDIT_CARD_V2", new SchemaMetadata(
            "CREDIT_CARD_V2",
            "2.0.0",
            "Consulta de cartões de crédito",
            "https://openfinance-brasil.github.io/areadesenvolvedor/#cartoes",
            "schemas/credit_card_v2.json"
        ),
        "PAYMENT_V2", new SchemaMetadata(
            "PAYMENT_V2",
            "2.0.0",
            "Iniciação de pagamentos",
            "https://openfinance-brasil.github.io/areadesenvolvedor/#pagamentos",
            "schemas/payment_v2.json"
        )
    );

    /**
     * Obtém o schema JSON para um tipo específico
     * Resultado é cacheado no Redis com TTL de 1 hora
     */
    @Cacheable(value = "schemas", key = "#schemaType")
    public String getSchema(String schemaType) {
        log.debug("Loading schema for type: {}", schemaType);

        SchemaMetadata metadata = SCHEMA_REGISTRY.get(schemaType);
        if (metadata == null) {
            log.error("Schema type not found: {}", schemaType);
            throw new SchemaNotFoundException("Schema type not found: " + schemaType);
        }

        try {
            ClassPathResource resource = new ClassPathResource(metadata.filePath());
            String schema = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            log.debug("Schema loaded successfully for type: {}", schemaType);
            return schema;
        } catch (IOException e) {
            log.error("Error loading schema file: {}", metadata.filePath(), e);
            throw new SchemaNotFoundException("Error loading schema file: " + metadata.filePath(), e);
        }
    }

    /**
     * Lista todos os schemas suportados
     */
    public List<SchemaInfo> listSchemas() {
        return SCHEMA_REGISTRY.values().stream()
            .map(metadata -> SchemaInfo.builder()
                .type(metadata.type())
                .version(metadata.version())
                .description(metadata.description())
                .specUrl(metadata.specUrl())
                .build())
            .toList();
    }

    /**
     * Verifica se um schema type é suportado
     */
    public boolean isSchemaSupported(String schemaType) {
        return SCHEMA_REGISTRY.containsKey(schemaType);
    }

    /**
     * Obtém metadata de um schema
     */
    public SchemaInfo getSchemaInfo(String schemaType) {
        SchemaMetadata metadata = SCHEMA_REGISTRY.get(schemaType);
        if (metadata == null) {
            throw new SchemaNotFoundException("Schema type not found: " + schemaType);
        }

        return SchemaInfo.builder()
            .type(metadata.type())
            .version(metadata.version())
            .description(metadata.description())
            .specUrl(metadata.specUrl())
            .build();
    }

    /**
     * Record para armazenar metadata dos schemas
     */
    private record SchemaMetadata(
        String type,
        String version,
        String description,
        String specUrl,
        String filePath
    ) {}
}
