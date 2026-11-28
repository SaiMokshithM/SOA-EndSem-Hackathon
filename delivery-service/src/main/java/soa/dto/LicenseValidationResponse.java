package soa.dto;

public record LicenseValidationResponse(
    boolean valid,
    String  reason,
    Long    licenseId,
    Long    assetId,
    Long    buyerId,
    int     remainingDownloads
) {}
