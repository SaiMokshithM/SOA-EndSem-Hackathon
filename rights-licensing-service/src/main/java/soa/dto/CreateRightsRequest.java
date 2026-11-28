package soa.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateRightsRequest(
    @NotNull(message = "assetId is required") Long assetId,
    @NotBlank(message = "licenseType is required") String licenseType,
    @NotNull(message = "price is required")
    @DecimalMin(value = "0.00", message = "Price must be non-negative") BigDecimal price,
    @Min(value = 1, message = "validityDays must be at least 1") int validityDays,
    @Min(value = 1, message = "maxDownloads must be at least 1") int maxDownloads
) {}
