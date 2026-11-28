package soa.service;

import soa.config.AssetCatalogClient;
import soa.dto.AssetResponse;
import soa.dto.CreateRightsRequest;
import soa.dto.RightsTermsResponse;
import soa.entity.RightsTerms;
import soa.exception.RightsException;
import soa.repository.RightsTermsRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RightsService {

    private final RightsTermsRepository rightsTermsRepository;
    private final AssetCatalogClient    assetCatalogClient;

    public RightsService(RightsTermsRepository rightsTermsRepository,
                         AssetCatalogClient assetCatalogClient) {
        this.rightsTermsRepository = rightsTermsRepository;
        this.assetCatalogClient    = assetCatalogClient;
    }

    /**
     * Defines license terms for an asset.
     * Step 1: Verify asset exists via Feign (GET /internal/assets/{id}).
     * Step 2: Verify caller is the asset owner (ownerId from Feign response).
     * Step 3: Persist and return the rights terms.
     */
    public RightsTermsResponse createRights(CreateRightsRequest req, Long callerId) {
        // ── Step 1: Fetch asset via Feign ──────────────────────────────────────
        AssetResponse asset;
        try {
            asset = assetCatalogClient.getAssetById(req.assetId());
        } catch (FeignException.NotFound e) {
            throw new RightsException("Asset not found with id: " + req.assetId(),
                    HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            throw new RightsException(
                    "Could not verify asset (asset-catalog-service unavailable): " + e.getMessage(),
                    HttpStatus.SERVICE_UNAVAILABLE);
        }

        // ── Step 2: Ownership check ────────────────────────────────────────────
        if (!asset.ownerId().equals(callerId)) {
            throw new RightsException(
                    "Only the asset owner can define rights for this asset", HttpStatus.FORBIDDEN);
        }

        // ── Step 3: Persist ────────────────────────────────────────────────────
        RightsTerms terms = new RightsTerms();
        terms.setAssetId(req.assetId());
        terms.setCreatorId(callerId);
        terms.setLicenseType(req.licenseType());
        terms.setPrice(req.price());
        terms.setValidityDays(req.validityDays());
        terms.setMaxDownloads(req.maxDownloads());
        terms.setCreatedAt(LocalDateTime.now());
        return toResponse(rightsTermsRepository.save(terms));
    }

    @Transactional(readOnly = true)
    public List<RightsTermsResponse> getRightsByAsset(Long assetId) {
        return rightsTermsRepository.findByAssetId(assetId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RightsTermsResponse getById(Long id) {
        return toResponse(rightsTermsRepository.findById(id)
                .orElseThrow(() -> new RightsException(
                        "Rights terms not found: " + id, HttpStatus.NOT_FOUND)));
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private RightsTermsResponse toResponse(RightsTerms t) {
        return new RightsTermsResponse(t.getId(), t.getAssetId(), t.getCreatorId(),
                t.getLicenseType(), t.getPrice(), t.getValidityDays(),
                t.getMaxDownloads(), t.getCreatedAt());
    }
}
