package soa.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RightsTermsResponse(
    Long id,
    Long assetId,
    Long creatorId,
    String licenseType,
    BigDecimal price,
    int validityDays,
    int maxDownloads,
    LocalDateTime createdAt
) {}
