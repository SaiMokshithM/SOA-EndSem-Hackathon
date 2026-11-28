package soa.config;

import soa.dto.IssueLicenseRequest;
import soa.dto.LicenseResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Calls rights-licensing-service to issue a license after order confirmation.
 * FeignConfig adds X-Internal-Key automatically.
 * Service name must match spring.application.name of rights-licensing-service.
 */
@FeignClient(name = "rights-licensing-service")
public interface RightsLicensingClient {

    @PostMapping("/internal/licenses/issue")
    LicenseResponse issueLicense(@RequestBody IssueLicenseRequest request);
}
