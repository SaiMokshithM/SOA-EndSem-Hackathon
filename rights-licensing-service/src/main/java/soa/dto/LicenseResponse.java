package soa.dto;

import java.time.LocalDateTime;

public record LicenseResponse(
    Long id,
    Long rightsTermsId,
    Long assetId,
    Long buyerId,
    String status,
    LocalDateTime issuedAt,
    LocalDateTime expiresAt,
    int downloadCount,
    int maxDownloads
) {}
