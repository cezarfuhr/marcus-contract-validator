package com.openfinance.validation.controller;

import com.openfinance.validation.dto.SchemaInfo;
import com.openfinance.validation.service.SchemaRegistryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
@Tag(name = "Schema Management", description = "APIs para gerenciamento de schemas Open Finance")
public class SchemaController {

    private final SchemaRegistryService schemaRegistryService;

    @GetMapping("/schemas")
    @Operation(summary = "Listar schemas suportados",
               description = "Retorna lista de todos os schemas Open Finance disponíveis para validação")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    public ResponseEntity<Map<String, List<SchemaInfo>>> listSchemas() {
        log.info("Listing available schemas");

        List<SchemaInfo> schemas = schemaRegistryService.listSchemas();

        Map<String, List<SchemaInfo>> response = new HashMap<>();
        response.put("schemas", schemas);

        return ResponseEntity.ok(response);
    }
}
