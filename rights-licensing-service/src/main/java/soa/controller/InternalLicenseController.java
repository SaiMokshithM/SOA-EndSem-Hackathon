package soa.controller;

import soa.dto.IssueLicenseRequest;
import soa.dto.LicenseResponse;
import soa.dto.LicenseValidationResponse;
import soa.service.LicenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Internal-only license endpoints — guarded by InternalKeyFilter (X-Internal-Key).
 * NOT reachable via the gateway (InternalBlockFilter → 404).
 *
 * Callers:
 *   POST /issue              ← order-service (after order is confirmed)
 *   GET  /{id}/validate      ← delivery-service (before generating download link)
 *   POST /{id}/increment-download ← delivery-service (on actual download)
 */
@RestController
@RequestMapping("/internal/licenses")
public class InternalLicenseController {

    private final LicenseService licenseService;

    public InternalLicenseController(LicenseService licenseService) {
        this.licenseService = licenseService;
    }

    @PostMapping("/issue")
    public ResponseEntity<LicenseResponse> issueLicense(
            @Valid @RequestBody IssueLicenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(licenseService.issueLicense(request));
    }

    @GetMapping("/{id}/validate")
    public ResponseEntity<LicenseValidationResponse> validate(@PathVariable("id") Long id) {
        return ResponseEntity.ok(licenseService.validate(id));
    }

    @PostMapping("/{id}/increment-download")
    public ResponseEntity<LicenseResponse> incrementDownload(@PathVariable("id") Long id) {
        return ResponseEntity.ok(licenseService.incrementDownload(id));
    }
}
