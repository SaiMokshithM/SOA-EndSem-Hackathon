package soa.config;

import soa.dto.AssetResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for asset-catalog-service.
 * Uses lb://asset-catalog-service (Eureka load-balanced).
 * The FeignConfig RequestInterceptor adds X-Internal-Key automatically.
 */
@FeignClient(name = "asset-catalog-service")
public interface AssetCatalogClient {

    /**
     * Fetches asset details including ownerId — used to verify that the
     * CREATOR calling POST /api/rights actually owns the asset.
     */
    @GetMapping("/internal/assets/{id}")
    AssetResponse getAssetById(@PathVariable("id") Long id);
}
