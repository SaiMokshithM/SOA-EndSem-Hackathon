package soa.dto;

import java.time.LocalDateTime;

public record AssetResponse(
        Long id,
        String title,
        String description,
        Double price,
        String fileUrl,
        String fileName,
        String category,
        Long creatorId,
        String creatorUsername,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
