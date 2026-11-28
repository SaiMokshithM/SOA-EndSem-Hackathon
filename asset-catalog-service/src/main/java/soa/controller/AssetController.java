package soa.controller;

import soa.dto.AssetRequest;
import soa.dto.AssetResponse;
import soa.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    /** POST /api/assets — CREATOR uploads a new asset */
    @PostMapping
    public ResponseEntity<AssetResponse> create(
            @Valid @RequestBody AssetRequest req,
            @RequestHeader("X-User-Id") Long creatorId,
            @RequestHeader("X-User-Roles") String roles) {

        if (!roles.contains("CREATOR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        // X-User-Roles header from gateway: extract username from header
        // We use creatorId from X-User-Id header (set by JwtGlobalFilter)
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetService.create(req, creatorId, "creator-" + creatorId));
    }

    /** GET /api/assets — All assets (public, no token needed) */
    @GetMapping
    public ResponseEntity<List<AssetResponse>> getAll() {
        return ResponseEntity.ok(assetService.getAll());
    }

    /** GET /api/assets/{id} — Get single asset */
    @GetMapping("/{id}")
    public ResponseEntity<AssetResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(assetService.getById(id));
    }

    /** GET /api/assets/my — Get my assets (CREATOR only) */
    @GetMapping("/my")
    public ResponseEntity<List<AssetResponse>> getMyAssets(
            @RequestHeader("X-User-Id") Long creatorId,
            @RequestHeader("X-User-Roles") String roles) {

        if (!roles.contains("CREATOR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(assetService.getMyAssets(creatorId));
    }

    /** PUT /api/assets/{id} — Update asset (CREATOR only, own asset) */
    @PutMapping("/{id}")
    public ResponseEntity<AssetResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody AssetRequest req,
            @RequestHeader("X-User-Id") Long creatorId,
            @RequestHeader("X-User-Roles") String roles) {

        if (!roles.contains("CREATOR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(assetService.update(id, req, creatorId));
    }

    /** DELETE /api/assets/{id} — Delete asset (CREATOR or ADMIN) */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Roles") String roles) {

        if (!roles.contains("CREATOR") && !roles.contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        assetService.delete(id, userId, roles);
        return ResponseEntity.noContent().build();
    }
}
