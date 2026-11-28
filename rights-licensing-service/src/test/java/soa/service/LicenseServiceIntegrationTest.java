package soa.service;

import soa.dto.*;
import soa.entity.License;
import soa.exception.RightsException;
import soa.repository.LicenseRepository;
import soa.repository.RightsTermsRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("LicenseService Integration Tests (H2)")
class LicenseServiceIntegrationTest {

    @Autowired
    private LicenseService licenseService;

    @Autowired
    private RightsTermsService rightsTermsService;

    @Autowired
    private LicenseRepository licenseRepository;

    @Autowired
    private RightsTermsRepository rightsTermsRepository;

    @Test
    @Order(1)
    @DisplayName("INTEGRATION POSITIVE: issueLicense with null rightsTermsId uses defaults and persists")
    void issueLicense_withNullRightsTermsId_persistsLicense() {
        IssueLicenseRequest req = new IssueLicenseRequest(200L, 100L, null);

        LicenseResponse response = licenseService.issueLicense(req);

        assertThat(response.id()).isNotNull();
        assertThat(response.status()).isEqualTo("ACTIVE");
        assertThat(response.maxDownloads()).isEqualTo(10);
        assertThat(response.downloadCount()).isEqualTo(0);
        assertThat(licenseRepository.count()).isEqualTo(1);
    }

    @Test
    @Order(2)
    @DisplayName("INTEGRATION POSITIVE: issueLicense with valid rightsTerms uses custom validity")
    void issueLicense_withRightsTermsId_usesCustomValidityAndDownloads() {
        CreateRightsTermsRequest termsReq = new CreateRightsTermsRequest(
                200L, "COMMERCIAL", new BigDecimal("29.99"), 180, 5
        );
        RightsTermsResponse terms = rightsTermsService.create(termsReq, 10L);

        IssueLicenseRequest req = new IssueLicenseRequest(200L, 100L, terms.id());

        LicenseResponse response = licenseService.issueLicense(req);

        assertThat(response.rightsTermsId()).isEqualTo(terms.id());
        assertThat(response.maxDownloads()).isEqualTo(5);
        assertThat(response.status()).isEqualTo("ACTIVE");
    }

    @Test
    @Order(3)
    @DisplayName("INTEGRATION POSITIVE: validate returns valid=true for freshly issued license")
    void validate_freshLicense_isValid() {
        LicenseResponse issued = licenseService.issueLicense(new IssueLicenseRequest(200L, 100L, null));

        LicenseValidationResponse result = licenseService.validate(issued.id());

        assertThat(result.valid()).isTrue();
        assertThat(result.reason()).isEqualTo("License is valid");
        assertThat(result.remainingDownloads()).isEqualTo(10);
    }

    @Test
    @Order(4)
    @DisplayName("INTEGRATION POSITIVE: incrementDownload increments count in DB")
    void incrementDownload_incrementsCountInDatabase() {
        LicenseResponse issued = licenseService.issueLicense(new IssueLicenseRequest(200L, 100L, null));

        licenseService.incrementDownload(issued.id());
        LicenseResponse afterIncrement = licenseService.incrementDownload(issued.id());

        assertThat(afterIncrement.downloadCount()).isEqualTo(2);
    }

    @Test
    @Order(5)
    @DisplayName("INTEGRATION POSITIVE: License becomes EXPIRED when download limit hit")
    void incrementDownload_maxHit_setsExpiredStatus() {
        CreateRightsTermsRequest termsReq = new CreateRightsTermsRequest(
                200L, "PERSONAL", new BigDecimal("4.99"), 30, 2
        );
        RightsTermsResponse terms = rightsTermsService.create(termsReq, 10L);
        LicenseResponse issued = licenseService.issueLicense(new IssueLicenseRequest(200L, 100L, terms.id()));

        licenseService.incrementDownload(issued.id());
        LicenseResponse afterSecond = licenseService.incrementDownload(issued.id());

        assertThat(afterSecond.status()).isEqualTo("EXPIRED");
        assertThat(afterSecond.downloadCount()).isEqualTo(2);
    }

    @Test
    @Order(6)
    @DisplayName("INTEGRATION NEGATIVE: validate REVOKED license returns valid=false")
    void validate_revokedLicense_returnsInvalid() {
        LicenseResponse issued = licenseService.issueLicense(new IssueLicenseRequest(200L, 100L, null));

        License lic = licenseRepository.findById(issued.id()).orElseThrow();
        lic.setStatus("REVOKED");
        licenseRepository.save(lic);

        LicenseValidationResponse result = licenseService.validate(issued.id());

        assertThat(result.valid()).isFalse();
        assertThat(result.reason()).contains("REVOKED");
    }

    @Test
    @Order(7)
    @DisplayName("INTEGRATION POSITIVE: getMyLicenses returns licenses for specific buyer")
    void getMyLicenses_returnsBuyerLicenses() {
        licenseService.issueLicense(new IssueLicenseRequest(200L, 100L, null));
        licenseService.issueLicense(new IssueLicenseRequest(201L, 100L, null));
        licenseService.issueLicense(new IssueLicenseRequest(202L, 999L, null));

        List<LicenseResponse> myLicenses = licenseService.getMyLicenses(100L);

        assertThat(myLicenses).hasSize(2);
        assertThat(myLicenses).allMatch(l -> l.buyerId().equals(100L));
    }

    @Test
    @Order(8)
    @DisplayName("INTEGRATION POSITIVE: Create rights terms persists to DB")
    void createRightsTerms_persistsToDatabase() {
        CreateRightsTermsRequest req = new CreateRightsTermsRequest(
                300L, "EXCLUSIVE", new BigDecimal("99.99"), 730, 1
        );

        RightsTermsResponse response = rightsTermsService.create(req, 10L);

        assertThat(response.id()).isNotNull();
        assertThat(response.licenseType()).isEqualTo("EXCLUSIVE");
        assertThat(rightsTermsRepository.count()).isEqualTo(1);
    }

    @Test
    @Order(9)
    @DisplayName("INTEGRATION POSITIVE: getByAsset returns only terms for that asset")
    void getByAsset_returnsCorrectTerms() {
        rightsTermsService.create(new CreateRightsTermsRequest(300L, "COMMERCIAL", new BigDecimal("10.00"), 90, 5), 10L);
        rightsTermsService.create(new CreateRightsTermsRequest(301L, "PERSONAL", new BigDecimal("5.00"), 30, 2), 10L);

        List<RightsTermsResponse> result = rightsTermsService.getByAsset(300L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).assetId()).isEqualTo(300L);
    }

    @Test
    @Order(10)
    @DisplayName("INTEGRATION NEGATIVE: validate non-existent licenseId throws RightsException")
    void validate_nonExistentLicenseId_throwsRightsException() {
        assertThatThrownBy(() -> licenseService.validate(99999L))
                .isInstanceOf(RightsException.class)
                .hasMessageContaining("License not found");
    }

    @Test
    @Order(11)
    @DisplayName("INTEGRATION NEGATIVE: issueLicense with non-existent rightsTermsId throws RightsException")
    void issueLicense_nonExistentRightsTermsId_throwsRightsException() {
        assertThatThrownBy(() -> licenseService.issueLicense(new IssueLicenseRequest(200L, 100L, 99999L)))
                .isInstanceOf(RightsException.class)
                .hasMessageContaining("Rights terms not found");
    }
}
