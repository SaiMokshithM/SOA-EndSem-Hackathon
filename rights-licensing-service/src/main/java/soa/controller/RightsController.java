package soa.controller;

import soa.dto.CreateRightsRequest;
import soa.dto.RightsTermsResponse;
import soa.service.RightsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rights")
public class RightsController {

    private final RightsService rightsService;

    public RightsController(RightsService rightsService) {
        this.rightsService = rightsService;
    }

    /**
     * CREATOR only.
     * Verifies asset ownership via Feign before persisting rights terms.
     */
    @PostMapping
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<RightsTermsResponse> createRights(
            @Valid @RequestBody CreateRightsRequest request,
            Authentication auth) {
        Long callerId = (Long) auth.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rightsService.createRights(request, callerId));
    }

    /** Any authenticated user — buyers need this to know what license options exist. */
    @GetMapping("/asset/{assetId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<RightsTermsResponse>> getRightsByAsset(
            @PathVariable("assetId") Long assetId) {
        return ResponseEntity.ok(rightsService.getRightsByAsset(assetId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RightsTermsResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(rightsService.getById(id));
    }
}
