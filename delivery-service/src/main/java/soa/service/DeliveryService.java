package soa.service;

import soa.config.DownloadTokenUtil;
import soa.config.RightsLicensingClient;
import soa.dto.DownloadLinkResponse;
import soa.dto.LicenseValidationResponse;
import soa.entity.DownloadAuditLog;
import soa.exception.DeliveryException;
import soa.repository.DownloadAuditLogRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@Transactional
public class DeliveryService {

    private final RightsLicensingClient     rightsClient;
    private final DownloadAuditLogRepository auditRepo;
    private final DownloadTokenUtil          tokenUtil;

    public DeliveryService(RightsLicensingClient rightsClient,
                           DownloadAuditLogRepository auditRepo,
                           DownloadTokenUtil tokenUtil) {
        this.rightsClient = rightsClient;
        this.auditRepo    = auditRepo;
        this.tokenUtil    = tokenUtil;
    }

    /**
     * Step A: Buyer requests a download link.
     *
     * 1. Validate the license via Feign (does NOT consume a download slot).
     * 2. Verify the authenticated buyer actually holds this license.
     * 3. Generate a short-lived signed token (HMAC-SHA256, 15 min TTL).
     * 4. Return the download URL with the token as a query param.
     */
    @Transactional(readOnly = true)
    public DownloadLinkResponse generateLink(Long licenseId, Long callerId) {
        LicenseValidationResponse v = callValidate(licenseId);

        if (!v.valid()) {
            throw new DeliveryException("License is not valid: " + v.reason(), HttpStatus.FORBIDDEN);
        }
        if (!v.buyerId().equals(callerId)) {
            throw new DeliveryException("This license does not belong to you", HttpStatus.FORBIDDEN);
        }

        String token = tokenUtil.generate(licenseId, callerId);
        return new DownloadLinkResponse(
                "/api/delivery/download?token=" + token,
                licenseId,
                v.assetId(),
                v.remainingDownloads(),
                LocalDateTime.now().plusSeconds(900)   // matches 15-min TTL
        );
    }

    /**
     * Step B: Buyer uses the signed token to download the asset.
     *
     * 1. Verify the HMAC-SHA256 token (signature + expiry).
     * 2. Confirm token userId matches the authenticated caller.
     * 3. Re-validate the license (counts could have changed since link generation).
     * 4. Increment download counter via Feign.
     * 5. Write an immutable audit log entry.
     * 6. Return mock file bytes (simulates streaming the actual file).
     */
    public byte[] download(String token, Long callerId, String ipAddress) {
        // ── 1. Verify token ───────────────────────────────────────────────────
        DownloadTokenUtil.TokenClaims claims;
        try {
            claims = tokenUtil.verify(token);
        } catch (Exception e) {
            throw new DeliveryException("Invalid or expired token: " + e.getMessage(),
                    HttpStatus.UNAUTHORIZED);
        }

        // ── 2. Caller identity check ──────────────────────────────────────────
        if (!claims.userId().equals(callerId)) {
            throw new DeliveryException("Token does not belong to the authenticated user",
                    HttpStatus.FORBIDDEN);
        }

        // ── 3. Re-validate license ────────────────────────────────────────────
        LicenseValidationResponse v = callValidate(claims.licenseId());
        if (!v.valid()) {
            throw new DeliveryException("License no longer valid: " + v.reason(),
                    HttpStatus.FORBIDDEN);
        }

        // ── 4. Consume one download slot ──────────────────────────────────────
        try {
            rightsClient.incrementDownload(claims.licenseId());
        } catch (Exception e) {
            throw new DeliveryException(
                    "Could not record download (rights-service unavailable): " + e.getMessage(),
                    HttpStatus.SERVICE_UNAVAILABLE);
        }

        // ── 5. Audit log ──────────────────────────────────────────────────────
        DownloadAuditLog entry = new DownloadAuditLog();
        entry.setLicenseId(claims.licenseId());
        entry.setAssetId(v.assetId());
        entry.setBuyerId(callerId);
        entry.setToken(token.length() > 512 ? token.substring(0, 512) : token);
        entry.setDownloadedAt(LocalDateTime.now());
        entry.setIpAddress(ipAddress);
        auditRepo.save(entry);

        // ── 6. Mock file content ──────────────────────────────────────────────
        String content = String.format(
            "[MOCK FILE CONTENT]%nAsset ID     : %d%nLicense ID   : %d%nBuyer ID     : %d%n" +
            "Downloaded at: %s%nRemaining    : %d downloads after this one%n",
            v.assetId(), claims.licenseId(), callerId,
            LocalDateTime.now(), v.remainingDownloads() - 1);
        return content.getBytes(StandardCharsets.UTF_8);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private LicenseValidationResponse callValidate(Long licenseId) {
        try {
            return rightsClient.validateLicense(licenseId);
        } catch (FeignException.NotFound e) {
            throw new DeliveryException("License not found: " + licenseId, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            throw new DeliveryException(
                    "Could not validate license (rights-service unavailable): " + e.getMessage(),
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
