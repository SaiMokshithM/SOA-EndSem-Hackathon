package soa.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
    Long id,
    Long buyerId,
    Long assetId,
    Long rightsTermsId,
    BigDecimal amount,
    String status,        // PENDING | CONFIRMED | CANCELLED | FAILED
    Long licenseId,       // populated only when status == CONFIRMED
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
