package com.openfinance.validation.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "validations", indexes = {
    @Index(name = "idx_schema_type", columnList = "schema_type"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_timestamp", columnList = "timestamp")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Validation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "validation_id", nullable = false, unique = true, length = 50)
    private String validationId;

    @Column(name = "schema_type", nullable = false, length = 50)
    private String schemaType;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "error_count", nullable = false)
    private Integer errorCount;

    @Column(name = "warning_count", nullable = false)
    private Integer warningCount;

    @Column(name = "fields_validated")
    private Integer fieldsValidated;

    @Column(name = "validation_time_ms")
    private Long validationTimeMs;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "cache_hit")
    private Boolean cacheHit;

    @Column(name = "errors", columnDefinition = "TEXT")
    private String errors;

    @Column(name = "warnings", columnDefinition = "TEXT")
    private String warnings;

    @PrePersist
    public void prePersist() {
        if (timestamp == null) {
            timestamp = Instant.now();
        }
        if (errorCount == null) {
            errorCount = 0;
        }
        if (warningCount == null) {
            warningCount = 0;
        }
        if (cacheHit == null) {
            cacheHit = false;
        }
    }
}
