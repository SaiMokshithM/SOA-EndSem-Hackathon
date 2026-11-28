package soa.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Immutable audit record — one row per successful download. */
@Entity
@Table(name = "download_audit_log")
public class DownloadAuditLog {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long licenseId;
    @Column(nullable = false) private Long assetId;
    @Column(nullable = false) private Long buyerId;
    @Column(nullable = false, length = 512) private String token;
    @Column(nullable = false) private LocalDateTime downloadedAt;
    @Column(length = 45)      private String ipAddress;

    public Long getId()                       { return id; }
    public Long getLicenseId()                { return licenseId; }
    public void setLicenseId(Long v)          { licenseId = v; }
    public Long getAssetId()                  { return assetId; }
    public void setAssetId(Long v)            { assetId = v; }
    public Long getBuyerId()                  { return buyerId; }
    public void setBuyerId(Long v)            { buyerId = v; }
    public String getToken()                  { return token; }
    public void setToken(String v)            { token = v; }
    public LocalDateTime getDownloadedAt()    { return downloadedAt; }
    public void setDownloadedAt(LocalDateTime v){ downloadedAt = v; }
    public String getIpAddress()              { return ipAddress; }
    public void setIpAddress(String v)        { ipAddress = v; }
}
