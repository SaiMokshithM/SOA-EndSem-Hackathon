package soa.dto;

import java.time.LocalDateTime;

public record DownloadLinkResponse(
    String  downloadUrl,       // /api/delivery/download?token=...
    Long    licenseId,
    Long    assetId,
    int     remainingDownloads,
    LocalDateTime tokenExpiresAt
) {}
