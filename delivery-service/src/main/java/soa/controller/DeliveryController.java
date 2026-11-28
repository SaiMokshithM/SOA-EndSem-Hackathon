package soa.controller;

import soa.dto.DownloadLinkResponse;
import soa.service.DeliveryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    /**
     * Step A: BUYER generates a time-limited signed download link.
     *
     * 1. Validates license via rights-licensing-service (Feign).
     * 2. Returns a signed token valid for 15 minutes.
     *
     * Example response:
     *   { "downloadUrl": "/api/delivery/download?token=abc.xyz", "licenseId": 1, ... }
     */
    @GetMapping("/{licenseId}/link")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<DownloadLinkResponse> generateLink(
            @PathVariable("licenseId") Long licenseId,
            Authentication auth) {
        Long callerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(deliveryService.generateLink(licenseId, callerId));
    }

    /**
     * Step B: BUYER downloads the asset using the signed token.
     *
     * Token is passed as ?token=... query parameter to avoid Spring MVC's
     * path-variable dot-truncation issue with Base64url-encoded values.
     *
     * Steps inside the service:
     *   1. Verify HMAC signature + expiry.
     *   2. Confirm token belongs to the caller.
     *   3. Re-validate the license (Feign).
     *   4. Increment download count (Feign).
     *   5. Write audit log.
     *   6. Return mock file bytes as octet-stream.
     */
    @GetMapping("/download")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> download(
            @RequestParam("token") String token,
            Authentication auth,
            HttpServletRequest req) {
        Long callerId = (Long) auth.getPrincipal();
        String ip     = req.getHeader("X-Forwarded-For") != null
                        ? req.getHeader("X-Forwarded-For").split(",")[0].trim()
                        : req.getRemoteAddr();

        byte[] content = deliveryService.download(token, callerId, ip);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"asset.txt\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content);
    }
}
