package soa.dto;

/** Sent by order-service to /internal/licenses/issue after payment is confirmed. */
public record IssueLicenseRequest(
    Long assetId,
    Long buyerId,
    Long rightsTermsId   // optional — null when no rights terms specified
) {}
