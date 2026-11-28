package soa.service;

import soa.dto.CreateRightsTermsRequest;
import soa.dto.RightsTermsResponse;
import soa.entity.RightsTerms;
import soa.exception.RightsException;
import soa.repository.RightsTermsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RightsTermsService {

    private final RightsTermsRepository rightsTermsRepository;

    public RightsTermsService(RightsTermsRepository rightsTermsRepository) {
        this.rightsTermsRepository = rightsTermsRepository;
    }

    /** CREATOR creates license terms for their asset. */
    public RightsTermsResponse create(CreateRightsTermsRequest req, Long creatorId) {
        RightsTerms terms = new RightsTerms();
        terms.setAssetId(req.assetId());
        terms.setCreatorId(creatorId);
        terms.setLicenseType(req.licenseType());
        terms.setPrice(req.price());
        terms.setValidityDays(req.validityDays());
        terms.setMaxDownloads(req.maxDownloads());
        terms.setCreatedAt(LocalDateTime.now());
        return toResponse(rightsTermsRepository.save(terms));
    }

    /** Get all rights terms for a specific asset (public). */
    @Transactional(readOnly = true)
    public List<RightsTermsResponse> getByAsset(Long assetId) {
        return rightsTermsRepository.findByAssetId(assetId)
                .stream().map(this::toResponse).toList();
    }

    /** Get all rights terms (ADMIN). */
    @Transactional(readOnly = true)
    public List<RightsTermsResponse> getAll() {
        return rightsTermsRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    /** Get single rights terms by ID. */
    @Transactional(readOnly = true)
    public RightsTermsResponse getById(Long id) {
        return toResponse(rightsTermsRepository.findById(id)
                .orElseThrow(() -> new RightsException("Rights terms not found: " + id, HttpStatus.NOT_FOUND)));
    }

    // ── helper ───────────────────────────────────────────────────────────────
    private RightsTermsResponse toResponse(RightsTerms t) {
        return new RightsTermsResponse(t.getId(), t.getAssetId(), t.getCreatorId(),
                t.getLicenseType(), t.getPrice(), t.getValidityDays(),
                t.getMaxDownloads(), t.getCreatedAt());
    }
}
