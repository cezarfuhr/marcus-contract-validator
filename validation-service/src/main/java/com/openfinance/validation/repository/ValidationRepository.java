package com.openfinance.validation.repository;

import com.openfinance.validation.domain.Validation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface ValidationRepository extends JpaRepository<Validation, Long> {

    Optional<Validation> findByValidationId(String validationId);

    Page<Validation> findBySchemaType(String schemaType, Pageable pageable);

    Page<Validation> findByStatus(String status, Pageable pageable);

    Page<Validation> findBySchemaTypeAndStatus(String schemaType, String status, Pageable pageable);

    @Query("SELECT v FROM Validation v WHERE v.timestamp >= :startDate AND v.timestamp <= :endDate")
    Page<Validation> findByTimestampBetween(
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate,
        Pageable pageable
    );

    @Query("SELECT COUNT(v) FROM Validation v WHERE v.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT COUNT(v) FROM Validation v WHERE v.schemaType = :schemaType")
    long countBySchemaType(@Param("schemaType") String schemaType);
}
