package soa.service;

import soa.dto.IssueLicenseRequest;
import soa.dto.LicenseResponse;
import soa.dto.LicenseValidationResponse;
import soa.entity.License;
import soa.entity.RightsTerms;
import soa.exception.RightsException;
import soa.repository.LicenseRepository;
import soa.repository.RightsTermsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LicenseService Unit Tests")
class LicenseServiceTest {

    @Mock private LicenseRepository licenseRepository;
    @Mock private RightsTermsRepository rightsTermsRepository;

    @InjectMocks
    private LicenseService licenseService;

    private License buildLicense(Long assetId, Long buyerId, String status,
                                  int downloadCount, int maxDownloads,
                                  LocalDateTime expiresAt) {
        License l = new License();
        l.setAssetId(assetId);
        l.setBuyerId(buyerId);
        l.setStatus(status);
        l.setIssuedAt(LocalDateTime.now());
        l.setExpiresAt(expiresAt);
        l.setDownloadCount(downloadCount);
        l.setMaxDownloads(maxDownloads);
        return l;
    }

    private License activeLicense;
    private RightsTerms rightsTerms;

    @BeforeEach
    void setUp() {
        activeLicense = buildLicense(200L, 100L, "ACTIVE", 0, 10,
                LocalDateTime.now().plusDays(365));

        rightsTerms = new RightsTerms();
        rightsTerms.setAssetId(200L);
        rightsTerms.setCreatorId(10L);
        rightsTerms.setLicenseType("COMMERCIAL");
        rightsTerms.setPrice(new BigDecimal("29.99"));
        rightsTerms.setValidityDays(180);
        rightsTerms.setMaxDownloads(5);
        rightsTerms.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("POSITIVE: issueLicense with null rightsTermsId uses default 365 days, 10 downloads")
    void issueLicense_withNullRightsTermsId_usesDefaults() {
        IssueLicenseRequest req = new IssueLicenseRequest(200L, 100L, null);
        when(licenseRepository.save(any(License.class))).thenReturn(activeLicense);

        LicenseResponse response = licenseService.issueLicense(req);

        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo("ACTIVE");
        assertThat(response.assetId()).isEqualTo(200L);
        assertThat(response.buyerId()).isEqualTo(100L);
        assertThat(response.maxDownloads()).isEqualTo(10);
        verify(rightsTermsRepository, never()).findById(any());
    }

    @Test
    @DisplayName("POSITIVE: issueLicense with valid rightsTermsId uses custom values")
    void issueLicense_withValidRightsTermsId_usesTermsValues() {
        IssueLicenseRequest req = new IssueLicenseRequest(200L, 100L, 5L);
        License licWithTerms = buildLicense(200L, 100L, "ACTIVE", 0, 5,
                LocalDateTime.now().plusDays(180));
        licWithTerms.setRightsTermsId(5L);

        when(rightsTermsRepository.findById(5L)).thenReturn(Optional.of(rightsTerms));
        when(licenseRepository.save(any(License.class))).thenReturn(licWithTerms);

        LicenseResponse response = licenseService.issueLicense(req);

        assertThat(response.rightsTermsId()).isEqualTo(5L);
        assertThat(response.maxDownloads()).isEqualTo(5);
    }

    @Test
    @DisplayName("NEGATIVE: issueLicense with non-existent rightsTermsId throws RightsException")
    void issueLicense_withInvalidRightsTermsId_throwsRightsException() {
        IssueLicenseRequest req = new IssueLicenseRequest(200L, 100L, 999L);
        when(rightsTermsRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> licenseService.issueLicense(req))
                .isInstanceOf(RightsException.class)
                .hasMessageContaining("Rights terms not found: 999");
    }

    @Test
    @DisplayName("POSITIVE: validate returns valid=true for active, non-expired license")
    void validate_withActiveLicense_returnsValid() {
        when(licenseRepository.findById(1L)).thenReturn(Optional.of(activeLicense));

        LicenseValidationResponse response = licenseService.validate(1L);

        assertThat(response.valid()).isTrue();
        assertThat(response.reason()).isEqualTo("License is valid");
        assertThat(response.remainingDownloads()).isEqualTo(10);
    }

    @Test
    @DisplayName("NEGATIVE: validate returns valid=false for expired license")
    void validate_withExpiredLicense_returnsInvalid() {
        License expired = buildLicense(200L, 100L, "ACTIVE", 0, 10,
                LocalDateTime.now().minusDays(1));
        when(licenseRepository.findById(1L)).thenReturn(Optional.of(expired));

        LicenseValidationResponse response = licenseService.validate(1L);

        assertThat(response.valid()).isFalse();
        assertThat(response.reason()).contains("expired");
    }

    @Test
    @DisplayName("NEGATIVE: validate returns valid=false for REVOKED license")
    void validate_withRevokedLicense_returnsInvalid() {
        License revoked = buildLicense(200L, 100L, "REVOKED", 0, 10,
                LocalDateTime.now().plusDays(365));
        when(licenseRepository.findById(1L)).thenReturn(Optional.of(revoked));

        LicenseValidationResponse response = licenseService.validate(1L);

        assertThat(response.valid()).isFalse();
        assertThat(response.reason()).contains("REVOKED");
    }

    @Test
    @DisplayName("NEGATIVE: validate returns valid=false when download limit reached")
    void validate_withDownloadLimitReached_returnsInvalid() {
        License maxed = buildLicense(200L, 100L, "ACTIVE", 10, 10,
                LocalDateTime.now().plusDays(365));
        when(licenseRepository.findById(1L)).thenReturn(Optional.of(maxed));

        LicenseValidationResponse response = licenseService.validate(1L);

        assertThat(response.valid()).isFalse();
        assertThat(response.reason()).contains("Download limit reached");
        assertThat(response.remainingDownloads()).isEqualTo(0);
    }

    @Test
    @DisplayName("NEGATIVE: validate with non-existent licenseId throws RightsException")
    void validate_withInvalidLicenseId_throwsRightsException() {
        when(licenseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> licenseService.validate(999L))
                .isInstanceOf(RightsException.class)
                .hasMessageContaining("License not found: 999");
    }

    @Test
    @DisplayName("POSITIVE: incrementDownload increments count")
    void incrementDownload_incrementsCount() {
        License lic3 = buildLicense(200L, 100L, "ACTIVE", 3, 10,
                LocalDateTime.now().plusDays(365));
        License lic4 = buildLicense(200L, 100L, "ACTIVE", 4, 10,
                LocalDateTime.now().plusDays(365));

        when(licenseRepository.findById(1L)).thenReturn(Optional.of(lic3));
        when(licenseRepository.save(any(License.class))).thenReturn(lic4);

        LicenseResponse response = licenseService.incrementDownload(1L);

        assertThat(response.downloadCount()).isEqualTo(4);
        assertThat(response.status()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("POSITIVE: incrementDownload sets EXPIRED when max downloads reached")
    void incrementDownload_whenMaxReached_setsExpiredStatus() {
        License lic9 = buildLicense(200L, 100L, "ACTIVE", 9, 10,
                LocalDateTime.now().plusDays(365));
        License licExpired = buildLicense(200L, 100L, "EXPIRED", 10, 10,
                LocalDateTime.now().plusDays(365));

        when(licenseRepository.findById(1L)).thenReturn(Optional.of(lic9));
        when(licenseRepository.save(any(License.class))).thenReturn(licExpired);

        LicenseResponse response = licenseService.incrementDownload(1L);

        assertThat(response.status()).isEqualTo("EXPIRED");
        assertThat(response.downloadCount()).isEqualTo(10);
    }

    @Test
    @DisplayName("NEGATIVE: incrementDownload with invalid id throws RightsException")
    void incrementDownload_withInvalidId_throwsRightsException() {
        when(licenseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> licenseService.incrementDownload(999L))
                .isInstanceOf(RightsException.class)
                .hasMessageContaining("License not found: 999");
    }

    @Test
    @DisplayName("POSITIVE: getMyLicenses returns all licenses for buyer")
    void getMyLicenses_returnsBuyerLicenses() {
        when(licenseRepository.findByBuyerId(100L)).thenReturn(List.of(activeLicense));

        List<LicenseResponse> result = licenseService.getMyLicenses(100L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).buyerId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("POSITIVE: getMyLicenses returns empty when buyer has no licenses")
    void getMyLicenses_noneForBuyer_returnsEmpty() {
        when(licenseRepository.findByBuyerId(999L)).thenReturn(List.of());

        List<LicenseResponse> result = licenseService.getMyLicenses(999L);
        assertThat(result).isEmpty();
    }
}
