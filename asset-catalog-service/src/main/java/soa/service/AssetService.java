package soa.service;

import soa.dto.AssetRequest;
import soa.dto.AssetResponse;
import soa.entity.Asset;
import soa.exception.AssetException;
import soa.repository.AssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AssetService {

    private final AssetRepository assetRepo;

    public AssetService(AssetRepository assetRepo) {
        this.assetRepo = assetRepo;
    }

    /** Create a new asset (CREATOR only) */
    public AssetResponse create(AssetRequest req, Long creatorId, String creatorUsername) {
        Asset asset = new Asset();
        asset.setTitle(req.title());
        asset.setDescription(req.description());
        asset.setPrice(req.price());
        asset.setFileUrl(req.fileUrl());
        asset.setFileName(req.fileName());
        asset.setCategory(req.category());
        asset.setCreatorId(creatorId);
        asset.setCreatorUsername(creatorUsername);
        return toResponse(assetRepo.save(asset));
    }

    /** Get all assets (public) */
    @Transactional(readOnly = true)
    public List<AssetResponse> getAll() {
        return assetRepo.findAll().stream().map(this::toResponse).toList();
    }

    /** Get asset by ID */
    @Transactional(readOnly = true)
    public AssetResponse getById(Long id) {
        return toResponse(findAsset(id));
    }

    /** Get assets by creator */
    @Transactional(readOnly = true)
    public List<AssetResponse> getMyAssets(Long creatorId) {
        return assetRepo.findByCreatorId(creatorId).stream().map(this::toResponse).toList();
    }

    /** Update asset (owner only) */
    public AssetResponse update(Long id, AssetRequest req, Long creatorId) {
        Asset asset = findAsset(id);
        if (!asset.getCreatorId().equals(creatorId)) {
            throw new AssetException("You can only update your own assets");
        }
        asset.setTitle(req.title());
        asset.setDescription(req.description());
        asset.setPrice(req.price());
        asset.setFileUrl(req.fileUrl());
        asset.setFileName(req.fileName());
        asset.setCategory(req.category());
        return toResponse(assetRepo.save(asset));
    }

    /** Delete asset (owner only) */
    public void delete(Long id, Long creatorId) {
        delete(id, creatorId, "");
    }

    /** Delete asset (owner or ADMIN) */
    public void delete(Long id, Long userId, String roles) {
        Asset asset = findAsset(id);
        boolean isAdmin = roles != null && roles.contains("ADMIN");
        if (!isAdmin && !asset.getCreatorId().equals(userId)) {
            throw new AssetException("You can only delete your own assets");
        }
        assetRepo.delete(asset);
    }

    private Asset findAsset(Long id) {
        return assetRepo.findById(id)
                .orElseThrow(() -> new AssetException("Asset not found with id: " + id));
    }

    private AssetResponse toResponse(Asset a) {
        return new AssetResponse(
                a.getId(), a.getTitle(), a.getDescription(),
                a.getPrice(), a.getFileUrl(), a.getFileName(), a.getCategory(),
                a.getCreatorId(), a.getCreatorUsername(),
                a.getCreatedAt(), a.getUpdatedAt()
        );
    }
}
