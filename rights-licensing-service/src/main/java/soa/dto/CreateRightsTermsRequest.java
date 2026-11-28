package soa.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateRightsTermsRequest(
    @NotNull(message = "assetId is required") Long assetId,
    @NotBlank(message = "licenseType is required") String licenseType,  // PERSONAL, COMMERCIAL, EXCLUSIVE
    @NotNull @DecimalMin("0.00") BigDecimal price,
    @NotNull @Min(1) Integer validityDays,
    @NotNull @Min(1) Integer maxDownloads
) {}
