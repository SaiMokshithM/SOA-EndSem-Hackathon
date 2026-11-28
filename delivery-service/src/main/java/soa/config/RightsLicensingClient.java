package soa.config;

import soa.dto.LicenseResponse;
import soa.dto.LicenseValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Calls rights-licensing-service internal endpoints.
 * FeignConfig adds X-Internal-Key automatically.
 */
@FeignClient(name = "rights-licensing-service")
public interface RightsLicensingClient {

    /** Check license validity — does NOT consume a download slot. */
    @GetMapping("/internal/licenses/{id}/validate")
    LicenseValidationResponse validateLicense(@PathVariable("id") Long licenseId);

    /** Increments downloadCount; auto-expires license when limit is reached. */
    @PostMapping("/internal/licenses/{id}/increment-download")
    LicenseResponse incrementDownload(@PathVariable("id") Long licenseId);
}
