package soa.controller;

import soa.dto.LicenseResponse;
import soa.service.LicenseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/licenses")
public class LicenseController {

    private final LicenseService licenseService;

    public LicenseController(LicenseService licenseService) {
        this.licenseService = licenseService;
    }

    /** BUYER only — returns licenses belonging to the authenticated buyer. */
    @GetMapping("/my")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<List<LicenseResponse>> getMyLicenses(Authentication auth) {
        Long buyerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(licenseService.getMyLicenses(buyerId));
    }
}
