package soa.dto;

/** Mirrors IssueLicenseRequest in rights-licensing-service. */
public record IssueLicenseRequest(Long assetId, Long buyerId, Long rightsTermsId) {}
