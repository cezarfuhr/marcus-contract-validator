package com.openfinance.validation.validator;

import com.fasterxml.jackson.databind.JsonNode;
import com.openfinance.validation.domain.ValidationError;
import com.openfinance.validation.domain.ValidationWarning;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validador específico para regras de negócio do Open Finance Brasil
 * que não são cobertas pelo JSON Schema
 */
@Slf4j
@Component
public class OpenFinanceValidator {

    // Padrões para validação
    private static final Pattern PIX_END_TO_END_ID_PATTERN =
        Pattern.compile("^E[0-9]{8}[0-9]{4}(0[1-9]|1[0-2])(0[1-9]|[12][0-9]|3[01]).*");

    private static final Pattern DECIMAL_2_PLACES_PATTERN =
        Pattern.compile("^\\d+\\.\\d{2}$");

    /**
     * Valida regras específicas do Pix Payment V2
     */
    public List<ValidationError> validatePixPaymentV2(JsonNode contract) {
        List<ValidationError> errors = new ArrayList<>();

        JsonNode data = contract.get("data");
        if (data == null) {
            errors.add(ValidationError.of("data", "Required field 'data' is missing"));
            return errors;
        }

        // Validar endToEndId (pattern específico do Pix)
        JsonNode endToEndId = data.get("endToEndId");
        if (endToEndId != null && endToEndId.isTextual()) {
            String value = endToEndId.asText();
            if (!PIX_END_TO_END_ID_PATTERN.matcher(value).matches()) {
                errors.add(ValidationError.builder()
                    .field("data.endToEndId")
                    .message("Invalid endToEndId format")
                    .actualValue(value)
                    .expectedType("string matching pattern: E[0-9]{8}[0-9]{4}(0[1-9]|1[0-2])(0[1-9]|[12][0-9]|3[01]).*")
                    .build());
            }
        }

        // Validar amount (deve ter exatamente 2 casas decimais)
        JsonNode amount = data.get("amount");
        if (amount != null && amount.isTextual()) {
            String value = amount.asText();
            if (!DECIMAL_2_PLACES_PATTERN.matcher(value).matches()) {
                errors.add(ValidationError.builder()
                    .field("data.amount")
                    .message("Amount must be a positive decimal with 2 decimal places")
                    .actualValue(value)
                    .expectedType("string (pattern: ^\\\\d+\\\\.\\\\d{2}$)")
                    .build());
            }

            // Validar que o valor é positivo
            try {
                double amountValue = Double.parseDouble(value);
                if (amountValue <= 0) {
                    errors.add(ValidationError.of("data.amount", "Amount must be positive"));
                }
            } catch (NumberFormatException e) {
                errors.add(ValidationError.of("data.amount", "Amount must be a valid number"));
            }
        }

        // Validar currency (deve ser BRL)
        JsonNode currency = data.get("currency");
        if (currency != null && currency.isTextual()) {
            String value = currency.asText();
            if (!"BRL".equals(value)) {
                errors.add(ValidationError.builder()
                    .field("data.currency")
                    .message("Currency must be BRL for Open Finance Brasil")
                    .actualValue(value)
                    .expectedType("BRL")
                    .build());
            }
        }

        return errors;
    }

    /**
     * Valida regras específicas do Account V2
     */
    public List<ValidationError> validateAccountV2(JsonNode contract) {
        List<ValidationError> errors = new ArrayList<>();

        JsonNode data = contract.get("data");
        if (data == null) {
            errors.add(ValidationError.of("data", "Required field 'data' is missing"));
            return errors;
        }

        // Validações específicas de conta
        // Por exemplo: validar formato de agência, conta, etc.

        return errors;
    }

    /**
     * Gera warnings para campos opcionais não fornecidos
     */
    public List<ValidationWarning> generateWarnings(String schemaType, JsonNode contract) {
        List<ValidationWarning> warnings = new ArrayList<>();

        if ("PIX_PAYMENT_V2".equals(schemaType)) {
            JsonNode data = contract.get("data");
            if (data != null) {
                // Verificar campos opcionais comuns
                if (!data.has("localInstrument")) {
                    warnings.add(ValidationWarning.of("data.localInstrument",
                        "Optional field not provided - defaults may be applied"));
                }
                if (!data.has("qrCode")) {
                    warnings.add(ValidationWarning.of("data.qrCode",
                        "Optional field 'qrCode' not provided"));
                }
            }
        }

        return warnings;
    }
}
