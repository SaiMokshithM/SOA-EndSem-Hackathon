package soa.service;

import soa.dto.IssueLicenseRequest;
import soa.dto.LicenseResponse;
import soa.dto.LicenseValidationResponse;
import soa.entity.License;
import soa.entity.RightsTerms;
import soa.exception.RightsException;
import soa.repository.LicenseRepository;
import soa.repository.RightsTermsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class LicenseService {

    private final LicenseRepository     licenseRepository;
    private final RightsTermsRepository rightsTermsRepository;

    public LicenseService(LicenseRepository licenseRepository,
                          RightsTermsRepository rightsTermsRepository) {
        this.licenseRepository     = licenseRepository;
        this.rightsTermsRepository = rightsTermsRepository;
    }

    @Transactional(readOnly = true)
    public List<LicenseResponse> getMyLicenses(Long buyerId) {
        return licenseRepository.findByBuyerId(buyerId).stream()
                .map(this::toResponse).toList();
    }

    /**
     * Called by order-service via POST /internal/licenses/issue after payment.
     * If rightsTermsId is null, finds or creates default terms so rights_terms_id is never null.
     */
    public LicenseResponse issueLicense(IssueLicenseRequest req) {
        int validityDays = 365; // default: 1 year
        int maxDownloads = 10;  // default: 10 downloads
        Long termsId = req.rightsTermsId();

        // If rightsTermsId is provided, look it up
        if (termsId != null) {
            RightsTerms terms = rightsTermsRepository.findById(termsId)
                    .orElseThrow(() -> new RightsException(
                            "Rights terms not found: " + req.rightsTermsId(), HttpStatus.NOT_FOUND));
            validityDays = terms.getValidityDays();
            maxDownloads = terms.getMaxDownloads();
        } else {
            // If rightsTermsId is null, use existing terms for the asset or create standard default terms
            List<RightsTerms> existing = rightsTermsRepository.findByAssetId(req.assetId());
            if (existing != null && !existing.isEmpty()) {
                RightsTerms terms = existing.get(0);
                termsId = terms.getId();
                validityDays = terms.getValidityDays();
                maxDownloads = terms.getMaxDownloads();
            } else {
                RightsTerms defaultTerms = new RightsTerms();
                defaultTerms.setAssetId(req.assetId());
                defaultTerms.setCreatorId(1L);
                defaultTerms.setLicenseType("STANDARD");
                defaultTerms.setPrice(java.math.BigDecimal.ZERO);
                defaultTerms.setValidityDays(validityDays);
                defaultTerms.setMaxDownloads(maxDownloads);
                defaultTerms.setCreatedAt(LocalDateTime.now());
                RightsTerms saved = rightsTermsRepository.save(defaultTerms);
                termsId = (saved != null && saved.getId() != null) ? saved.getId() : 1L;
            }
        }

        License license = new License();
        license.setRightsTermsId(termsId);
        license.setAssetId(req.assetId());
        license.setBuyerId(req.buyerId());
        license.setStatus("ACTIVE");
        license.setIssuedAt(LocalDateTime.now());
        license.setExpiresAt(LocalDateTime.now().plusDays(validityDays));
        license.setDownloadCount(0);
        license.setMaxDownloads(maxDownloads);
        return toResponse(licenseRepository.save(license));
    }

    /**
     * Called by delivery-service via GET /internal/licenses/{id}/validate.
     */
    @Transactional(readOnly = true)
    public LicenseValidationResponse validate(Long licenseId) {
        License lic = licenseRepository.findById(licenseId)
                .orElseThrow(() -> new RightsException(
                        "License not found: " + licenseId, HttpStatus.NOT_FOUND));

        if (!"ACTIVE".equals(lic.getStatus())) {
            return invalid(licenseId, lic, "License status is " + lic.getStatus());
        }
        if (lic.getExpiresAt().isBefore(LocalDateTime.now())) {
            return invalid(licenseId, lic, "License has expired");
        }
        int remaining = lic.getMaxDownloads() - lic.getDownloadCount();
        if (remaining <= 0) {
            return invalid(licenseId, lic, "Download limit reached");
        }
        return new LicenseValidationResponse(true, "License is valid",
                licenseId, lic.getAssetId(), lic.getBuyerId(), remaining);
    }

    /**
     * Called by delivery-service via POST /internal/licenses/{id}/increment-download.
     */
    public LicenseResponse incrementDownload(Long licenseId) {
        License lic = licenseRepository.findById(licenseId)
                .orElseThrow(() -> new RightsException(
                        "License not found: " + licenseId, HttpStatus.NOT_FOUND));
        lic.setDownloadCount(lic.getDownloadCount() + 1);
        if (lic.getDownloadCount() >= lic.getMaxDownloads()) {
            lic.setStatus("EXPIRED");
        }
        return toResponse(licenseRepository.save(lic));
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private LicenseValidationResponse invalid(Long id, License l, String reason) {
        return new LicenseValidationResponse(false, reason, id,
                l.getAssetId(), l.getBuyerId(), 0);
    }

    private LicenseResponse toResponse(License l) {
        return new LicenseResponse(l.getId(), l.getRightsTermsId(), l.getAssetId(),
                l.getBuyerId(), l.getStatus(), l.getIssuedAt(), l.getExpiresAt(),
                l.getDownloadCount(), l.getMaxDownloads());
    }
}
