package soa.dto;

import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
    @NotNull(message = "assetId is required") Long assetId,
    Long rightsTermsId   // optional — if null, default license terms used
) {}
