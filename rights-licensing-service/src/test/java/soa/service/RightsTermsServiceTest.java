package soa.service;

import soa.dto.CreateRightsTermsRequest;
import soa.dto.RightsTermsResponse;
import soa.entity.RightsTerms;
import soa.exception.RightsException;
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
@DisplayName("RightsTermsService Unit Tests")
class RightsTermsServiceTest {

    @Mock private RightsTermsRepository rightsTermsRepository;
    @InjectMocks private RightsTermsService rightsTermsService;

    private RightsTerms buildTerms(Long assetId, Long creatorId, String licenseType,
                                    BigDecimal price, int validityDays, int maxDownloads) {
        RightsTerms t = new RightsTerms();
        t.setAssetId(assetId);
        t.setCreatorId(creatorId);
        t.setLicenseType(licenseType);
        t.setPrice(price);
        t.setValidityDays(validityDays);
        t.setMaxDownloads(maxDownloads);
        t.setCreatedAt(LocalDateTime.now());
        return t;
    }

    private RightsTerms sampleTerms;

    @BeforeEach
    void setUp() {
        sampleTerms = buildTerms(200L, 10L, "COMMERCIAL",
                new BigDecimal("29.99"), 365, 10);
    }

    @Test
    @DisplayName("POSITIVE: Create rights terms saves and returns response")
    void create_withValidRequest_returnsRightsTermsResponse() {
        CreateRightsTermsRequest req = new CreateRightsTermsRequest(
                200L, "COMMERCIAL", new BigDecimal("29.99"), 365, 10);

        when(rightsTermsRepository.save(any(RightsTerms.class))).thenReturn(sampleTerms);

        RightsTermsResponse response = rightsTermsService.create(req, 10L);

        assertThat(response).isNotNull();
        assertThat(response.assetId()).isEqualTo(200L);
        assertThat(response.creatorId()).isEqualTo(10L);
        assertThat(response.licenseType()).isEqualTo("COMMERCIAL");
        assertThat(response.price()).isEqualByComparingTo(new BigDecimal("29.99"));
        assertThat(response.validityDays()).isEqualTo(365);
        assertThat(response.maxDownloads()).isEqualTo(10);
        verify(rightsTermsRepository, times(1)).save(any(RightsTerms.class));
    }

    @Test
    @DisplayName("POSITIVE: Create PERSONAL license type works correctly")
    void create_withPersonalLicenseType_returnsCorrectType() {
        CreateRightsTermsRequest req = new CreateRightsTermsRequest(
                200L, "PERSONAL", new BigDecimal("9.99"), 90, 3);
        RightsTerms personalTerms = buildTerms(200L, 10L, "PERSONAL",
                new BigDecimal("9.99"), 90, 3);

        when(rightsTermsRepository.save(any())).thenReturn(personalTerms);

        RightsTermsResponse response = rightsTermsService.create(req, 10L);

        assertThat(response.licenseType()).isEqualTo("PERSONAL");
        assertThat(response.validityDays()).isEqualTo(90);
    }

    @Test
    @DisplayName("POSITIVE: Create EXCLUSIVE license type works correctly")
    void create_withExclusiveLicenseType_returnsCorrectType() {
        CreateRightsTermsRequest req = new CreateRightsTermsRequest(
                300L, "EXCLUSIVE", new BigDecimal("99.99"), 730, 1);
        RightsTerms exclusiveTerms = buildTerms(300L, 10L, "EXCLUSIVE",
                new BigDecimal("99.99"), 730, 1);

        when(rightsTermsRepository.save(any())).thenReturn(exclusiveTerms);

        RightsTermsResponse response = rightsTermsService.create(req, 10L);

        assertThat(response.licenseType()).isEqualTo("EXCLUSIVE");
        assertThat(response.maxDownloads()).isEqualTo(1);
    }

    @Test
    @DisplayName("POSITIVE: getByAsset returns terms for given assetId")
    void getByAsset_withValidAssetId_returnsTermsList() {
        when(rightsTermsRepository.findByAssetId(200L)).thenReturn(List.of(sampleTerms));

        List<RightsTermsResponse> result = rightsTermsService.getByAsset(200L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).assetId()).isEqualTo(200L);
    }

    @Test
    @DisplayName("POSITIVE: getByAsset returns empty list for unknown asset")
    void getByAsset_noTermsForAsset_returnsEmpty() {
        when(rightsTermsRepository.findByAssetId(999L)).thenReturn(List.of());

        List<RightsTermsResponse> result = rightsTermsService.getByAsset(999L);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("POSITIVE: getAll returns all rights terms in system")
    void getAll_returnsAllTerms() {
        RightsTerms terms2 = buildTerms(201L, 11L, "EXCLUSIVE",
                new BigDecimal("99.99"), 730, 1);
        when(rightsTermsRepository.findAll()).thenReturn(List.of(sampleTerms, terms2));

        List<RightsTermsResponse> result = rightsTermsService.getAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(1).licenseType()).isEqualTo("EXCLUSIVE");
    }

    @Test
    @DisplayName("POSITIVE: getById with valid ID returns correct terms")
    void getById_withValidId_returnsTerms() {
        when(rightsTermsRepository.findById(1L)).thenReturn(Optional.of(sampleTerms));

        RightsTermsResponse response = rightsTermsService.getById(1L);

        assertThat(response.licenseType()).isEqualTo("COMMERCIAL");
    }

    @Test
    @DisplayName("NEGATIVE: getById with invalid ID throws RightsException")
    void getById_withInvalidId_throwsRightsException() {
        when(rightsTermsRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rightsTermsService.getById(999L))
                .isInstanceOf(RightsException.class)
                .hasMessageContaining("Rights terms not found: 999");
    }
}
