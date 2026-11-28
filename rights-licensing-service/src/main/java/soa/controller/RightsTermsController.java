package soa.controller;

import soa.dto.CreateRightsTermsRequest;
import soa.dto.RightsTermsResponse;
import soa.service.RightsTermsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rights-terms")
public class RightsTermsController {

    private final RightsTermsService rightsTermsService;

    public RightsTermsController(RightsTermsService rightsTermsService) {
        this.rightsTermsService = rightsTermsService;
    }

    /**
     * CREATOR defines license terms for their asset.
     * e.g. PERSONAL license: 365 days, 5 downloads
     */
    @PostMapping
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<RightsTermsResponse> create(
            @Valid @RequestBody CreateRightsTermsRequest req,
            Authentication auth) {
        Long creatorId = (Long) auth.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rightsTermsService.create(req, creatorId));
    }

    /** Public — view all license terms for a specific asset. */
    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<RightsTermsResponse>> getByAsset(@PathVariable("assetId") Long assetId) {
        return ResponseEntity.ok(rightsTermsService.getByAsset(assetId));
    }

    /** Public — view single rights terms by ID. */
    @GetMapping("/{id}")
    public ResponseEntity<RightsTermsResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(rightsTermsService.getById(id));
    }

    /** ADMIN — view all rights terms. */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RightsTermsResponse>> getAll() {
        return ResponseEntity.ok(rightsTermsService.getAll());
    }
}
