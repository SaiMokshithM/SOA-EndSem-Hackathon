package soa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssetRequest(
        @NotBlank String title,
        String description,
        @NotNull @Positive Double price,
        String fileUrl,
        @NotBlank String fileName,
        String category
) {}
