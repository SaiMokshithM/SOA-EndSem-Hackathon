package soa.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Mirrors asset-catalog-service AssetResponse — used to deserialize Feign response. */
public record AssetResponse(
    Long id,
    String title,
    String type,
    String category,
    BigDecimal price,
    Long ownerId,
    String fileName,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
