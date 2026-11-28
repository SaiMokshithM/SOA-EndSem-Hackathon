package soa.service;

import soa.dto.AssetRequest;
import soa.dto.AssetResponse;
import soa.entity.Asset;
import soa.exception.AssetException;
import soa.repository.AssetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AssetService Unit Tests")
class AssetServiceTest {

    @Mock
    private AssetRepository assetRepo;

    @InjectMocks
    private AssetService assetService;

    private Asset sampleAsset;

    @BeforeEach
    void setUp() {
        sampleAsset = new Asset();
        sampleAsset.setId(1L);
        sampleAsset.setTitle("Test Image");
        sampleAsset.setDescription("A test digital asset");
        sampleAsset.setPrice(9.99);
        sampleAsset.setFileUrl("https://storage.example.com/test.jpg");
        sampleAsset.setFileName("test.jpg");
        sampleAsset.setCategory("Photography");
        sampleAsset.setCreatorId(10L);
        sampleAsset.setCreatorUsername("creator1");
    }

    @Test
    @DisplayName("POSITIVE: Create asset with valid data returns AssetResponse")
    void create_withValidRequest_returnsAssetResponse() {
        AssetRequest req = new AssetRequest("Test Image", "A test digital asset", 9.99,
                "https://storage.example.com/test.jpg", "test.jpg", "Photography");

        when(assetRepo.save(any(Asset.class))).thenReturn(sampleAsset);

        AssetResponse response = assetService.create(req, 10L, "creator1");

        assertThat(response).isNotNull();
        assertThat(response.title()).isEqualTo("Test Image");
        assertThat(response.price()).isEqualTo(9.99);
        assertThat(response.creatorId()).isEqualTo(10L);
        assertThat(response.creatorUsername()).isEqualTo("creator1");
        verify(assetRepo, times(1)).save(any(Asset.class));
    }

    @Test
    @DisplayName("POSITIVE: Create sets correct category and fileName")
    void create_setsAllFields_correctly() {
        AssetRequest req = new AssetRequest("Music Track", "Background music", 4.99,
                "https://cdn.example.com/track.mp3", "track.mp3", "Music");

        Asset musicAsset = new Asset();
        musicAsset.setId(2L);
        musicAsset.setTitle("Music Track");
        musicAsset.setCategory("Music");
        musicAsset.setFileName("track.mp3");
        musicAsset.setCreatorId(10L);
        musicAsset.setCreatorUsername("creator1");
        musicAsset.setPrice(4.99);
        musicAsset.setFileUrl("https://cdn.example.com/track.mp3");

        when(assetRepo.save(any(Asset.class))).thenReturn(musicAsset);

        AssetResponse response = assetService.create(req, 10L, "creator1");

        assertThat(response.category()).isEqualTo("Music");
        assertThat(response.fileName()).isEqualTo("track.mp3");
    }

    @Test
    @DisplayName("POSITIVE: getAll returns list of all assets")
    void getAll_returnsAllAssets() {
        Asset asset2 = new Asset();
        asset2.setId(2L);
        asset2.setTitle("Video Clip");
        asset2.setPrice(14.99);
        asset2.setFileName("clip.mp4");
        asset2.setCreatorId(11L);
        asset2.setCreatorUsername("creator2");

        when(assetRepo.findAll()).thenReturn(List.of(sampleAsset, asset2));

        List<AssetResponse> result = assetService.getAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).title()).isEqualTo("Test Image");
        assertThat(result.get(1).title()).isEqualTo("Video Clip");
    }

    @Test
    @DisplayName("POSITIVE: getAll returns empty list when no assets exist")
    void getAll_whenNoAssets_returnsEmptyList() {
        when(assetRepo.findAll()).thenReturn(List.of());

        List<AssetResponse> result = assetService.getAll();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("POSITIVE: getById with valid ID returns correct asset")
    void getById_withValidId_returnsAsset() {
        when(assetRepo.findById(1L)).thenReturn(Optional.of(sampleAsset));

        AssetResponse response = assetService.getById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Test Image");
    }

    @Test
    @DisplayName("NEGATIVE: getById with invalid ID throws AssetException")
    void getById_withInvalidId_throwsAssetException() {
        when(assetRepo.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assetService.getById(999L))
                .isInstanceOf(AssetException.class)
                .hasMessageContaining("Asset not found with id: 999");
    }

    @Test
    @DisplayName("POSITIVE: getMyAssets returns only assets belonging to creator")
    void getMyAssets_returnsOnlyCreatorsAssets() {
        when(assetRepo.findByCreatorId(10L)).thenReturn(List.of(sampleAsset));

        List<AssetResponse> result = assetService.getMyAssets(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).creatorId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("POSITIVE: getMyAssets returns empty list for creator with no assets")
    void getMyAssets_forCreatorWithNoAssets_returnsEmpty() {
        when(assetRepo.findByCreatorId(99L)).thenReturn(List.of());

        List<AssetResponse> result = assetService.getMyAssets(99L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("POSITIVE: update by owner updates and returns updated asset")
    void update_byOwner_updatesSuccessfully() {
        AssetRequest updateReq = new AssetRequest("Updated Image", "Updated desc", 19.99,
                "https://new-url.com/img.jpg", "img.jpg", "Art");

        Asset updatedAsset = new Asset();
        updatedAsset.setId(1L);
        updatedAsset.setTitle("Updated Image");
        updatedAsset.setPrice(19.99);
        updatedAsset.setFileName("img.jpg");
        updatedAsset.setCreatorId(10L);
        updatedAsset.setCreatorUsername("creator1");

        when(assetRepo.findById(1L)).thenReturn(Optional.of(sampleAsset));
        when(assetRepo.save(any(Asset.class))).thenReturn(updatedAsset);

        AssetResponse response = assetService.update(1L, updateReq, 10L);

        assertThat(response.title()).isEqualTo("Updated Image");
        assertThat(response.price()).isEqualTo(19.99);
    }

    @Test
    @DisplayName("NEGATIVE: update by non-owner throws AssetException")
    void update_byNonOwner_throwsAssetException() {
        AssetRequest updateReq = new AssetRequest("Hacked", "desc", 0.0, "url", "file.txt", "Art");

        when(assetRepo.findById(1L)).thenReturn(Optional.of(sampleAsset));

        assertThatThrownBy(() -> assetService.update(1L, updateReq, 99L))
                .isInstanceOf(AssetException.class)
                .hasMessageContaining("You can only update your own assets");

        verify(assetRepo, never()).save(any());
    }

    @Test
    @DisplayName("POSITIVE: delete by owner deletes asset successfully")
    void delete_byOwner_deletesSuccessfully() {
        when(assetRepo.findById(1L)).thenReturn(Optional.of(sampleAsset));

        assetService.delete(1L, 10L);

        verify(assetRepo, times(1)).delete(sampleAsset);
    }

    @Test
    @DisplayName("NEGATIVE: delete by non-owner throws AssetException")
    void delete_byNonOwner_throwsAssetException() {
        when(assetRepo.findById(1L)).thenReturn(Optional.of(sampleAsset));

        assertThatThrownBy(() -> assetService.delete(1L, 99L))
                .isInstanceOf(AssetException.class)
                .hasMessageContaining("You can only delete your own assets");

        verify(assetRepo, never()).delete(any());
    }

    @Test
    @DisplayName("NEGATIVE: delete non-existent asset throws AssetException")
    void delete_nonExistentAsset_throwsAssetException() {
        when(assetRepo.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assetService.delete(999L, 10L))
                .isInstanceOf(AssetException.class)
                .hasMessageContaining("Asset not found");
    }
}
