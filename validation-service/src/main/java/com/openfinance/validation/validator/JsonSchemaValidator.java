package com.openfinance.validation.validator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.openfinance.validation.domain.ValidationError;
import com.openfinance.validation.domain.ValidationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JsonSchemaValidator {

    private final ObjectMapper objectMapper;

    /**
     * Valida um contrato JSON contra um schema JSON Schema Draft 7
     *
     * @param schemaJson Schema JSON como string
     * @param contract   Contrato a ser validado
     * @return Resultado da validação
     */
    public ValidationResult validate(String schemaJson, JsonNode contract) {
        try {
            log.debug("Starting JSON Schema validation");

            // Criar factory para JSON Schema Draft 7
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);

            // Parsear schema
            JsonNode schemaNode = objectMapper.readTree(schemaJson);
            JsonSchema schema = factory.getSchema(schemaNode);

            // Validar contrato
            Set<ValidationMessage> validationMessages = schema.validate(contract);

            if (validationMessages.isEmpty()) {
                log.debug("Validation successful - no errors found");
                return ValidationResult.builder()
                    .valid(true)
                    .fieldsValidated(countFields(contract))
                    .build();
            }

            // Converter mensagens de validação em erros
            List<ValidationError> errors = validationMessages.stream()
                .map(this::convertToValidationError)
                .collect(Collectors.toList());

            log.debug("Validation failed with {} errors", errors.size());

            return ValidationResult.builder()
                .valid(false)
                .errors(errors)
                .fieldsValidated(countFields(contract))
                .build();

        } catch (Exception e) {
            log.error("Error during JSON Schema validation", e);
            return ValidationResult.builder()
                .valid(false)
                .errors(List.of(ValidationError.builder()
                    .field("schema")
                    .message("Schema validation error: " + e.getMessage())
                    .build()))
                .build();
        }
    }

    /**
     * Converte ValidationMessage do NetworkNT para nosso ValidationError
     */
    private ValidationError convertToValidationError(ValidationMessage message) {
        return ValidationError.builder()
            .field(message.getPath())
            .message(message.getMessage())
            .code(message.getType())
            .build();
    }

    /**
     * Conta recursivamente quantos campos existem no JSON
     */
    private int countFields(JsonNode node) {
        if (node == null) {
            return 0;
        }

        if (node.isObject()) {
            int count = 0;
            node.fields().forEachRemaining(entry -> {
                // Não conta o próprio objeto, apenas seus campos
            });
            return node.size() + node.fields().toString().split(",").length;
        } else if (node.isArray()) {
            int count = 0;
            for (JsonNode item : node) {
                count += countFields(item);
            }
            return count;
        }

        return 1;
    }
}
