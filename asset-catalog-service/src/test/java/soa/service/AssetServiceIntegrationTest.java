package soa.service;

import soa.dto.AssetRequest;
import soa.dto.AssetResponse;
import soa.exception.AssetException;
import soa.repository.AssetRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("AssetService Integration Tests (H2)")
class AssetServiceIntegrationTest {

    @Autowired
    private AssetService assetService;

    @Autowired
    private AssetRepository assetRepository;

    private AssetRequest validRequest() {
        return new AssetRequest("My Photo", "A great photo", 9.99,
                "https://cdn.example.com/photo.jpg", "photo.jpg", "Photography");
    }

    @Test
    @Order(1)
    @DisplayName("INTEGRATION POSITIVE: Create asset persists to H2 database")
    void create_assetPersistsToDatabase() {
        AssetResponse response = assetService.create(validRequest(), 10L, "creator1");

        assertThat(response.id()).isNotNull();
        assertThat(response.title()).isEqualTo("My Photo");
        assertThat(response.creatorId()).isEqualTo(10L);
        assertThat(assetRepository.count()).isEqualTo(1);
    }

    @Test
    @Order(2)
    @DisplayName("INTEGRATION POSITIVE: getAll returns all assets from database")
    void getAll_returnsAllPersistedAssets() {
        assetService.create(validRequest(), 10L, "creator1");
        assetService.create(new AssetRequest("Video", "clip", 19.99, "url", "clip.mp4", "Video"),
                11L, "creator2");

        List<AssetResponse> all = assetService.getAll();

        assertThat(all).hasSize(2);
    }

    @Test
    @Order(3)
    @DisplayName("INTEGRATION POSITIVE: getById retrieves correct asset from DB")
    void getById_returnsCorrectAsset() {
        AssetResponse created = assetService.create(validRequest(), 10L, "creator1");

        AssetResponse found = assetService.getById(created.id());

        assertThat(found.title()).isEqualTo("My Photo");
        assertThat(found.id()).isEqualTo(created.id());
    }

    @Test
    @Order(4)
    @DisplayName("INTEGRATION POSITIVE: getMyAssets returns only creator's assets")
    void getMyAssets_returnsOnlyForCreator() {
        assetService.create(validRequest(), 10L, "creator1");
        assetService.create(new AssetRequest("Other", "desc", 5.0, "url", "file.jpg", "Art"),
                99L, "creator99");

        List<AssetResponse> myAssets = assetService.getMyAssets(10L);

        assertThat(myAssets).hasSize(1);
        assertThat(myAssets.get(0).creatorUsername()).isEqualTo("creator1");
    }

    @Test
    @Order(5)
    @DisplayName("INTEGRATION POSITIVE: Update asset by owner reflects changes in DB")
    void update_byOwner_changesPersistedInDB() {
        AssetResponse created = assetService.create(validRequest(), 10L, "creator1");

        AssetRequest updateReq = new AssetRequest("Updated Title", "New desc", 14.99,
                "https://cdn.example.com/new.jpg", "new.jpg", "Art");

        AssetResponse updated = assetService.update(created.id(), updateReq, 10L);

        assertThat(updated.title()).isEqualTo("Updated Title");
        assertThat(updated.price()).isEqualTo(14.99);

        AssetResponse fromDb = assetService.getById(created.id());
        assertThat(fromDb.title()).isEqualTo("Updated Title");
    }

    @Test
    @Order(6)
    @DisplayName("INTEGRATION NEGATIVE: Update by non-owner throws AssetException")
    void update_byNonOwner_throwsAssetException() {
        AssetResponse created = assetService.create(validRequest(), 10L, "creator1");
        AssetRequest updateReq = new AssetRequest("Hacked", "x", 1.0, "url", "x.jpg", "Art");

        assertThatThrownBy(() -> assetService.update(created.id(), updateReq, 999L))
                .isInstanceOf(AssetException.class)
                .hasMessageContaining("You can only update your own assets");
    }

    @Test
    @Order(7)
    @DisplayName("INTEGRATION POSITIVE: Delete by owner removes asset from DB")
    void delete_byOwner_removesFromDatabase() {
        AssetResponse created = assetService.create(validRequest(), 10L, "creator1");

        assetService.delete(created.id(), 10L);

        assertThat(assetRepository.count()).isEqualTo(0);
    }

    @Test
    @Order(8)
    @DisplayName("INTEGRATION NEGATIVE: Delete by non-owner throws AssetException, asset stays in DB")
    void delete_byNonOwner_throwsExceptionAndKeepsAsset() {
        AssetResponse created = assetService.create(validRequest(), 10L, "creator1");

        assertThatThrownBy(() -> assetService.delete(created.id(), 999L))
                .isInstanceOf(AssetException.class)
                .hasMessageContaining("You can only delete your own assets");

        assertThat(assetRepository.count()).isEqualTo(1);
    }

    @Test
    @Order(9)
    @DisplayName("INTEGRATION NEGATIVE: getById with non-existent ID throws AssetException")
    void getById_nonExistent_throwsAssetException() {
        assertThatThrownBy(() -> assetService.getById(99999L))
                .isInstanceOf(AssetException.class)
                .hasMessageContaining("Asset not found");
    }
}
