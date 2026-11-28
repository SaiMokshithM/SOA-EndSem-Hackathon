package soa.dto;

/**
 * Returned by GET /internal/licenses/{id}/validate.
 * delivery-service uses this to decide whether to serve the asset.
 * On valid=true, it also gets the assetId + buyerId to embed in the signed token.
 */
public record LicenseValidationResponse(
    boolean valid,
    String  reason,
    Long    licenseId,
    Long    assetId,
    Long    buyerId,
    int     remainingDownloads
) {}
