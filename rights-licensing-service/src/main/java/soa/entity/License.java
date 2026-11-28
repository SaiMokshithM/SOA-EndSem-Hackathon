package soa.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "licenses")
public class License {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long rightsTermsId;

    @Column(nullable = false)
    private Long assetId;

    @Column(nullable = false)
    private Long buyerId;

    /** ACTIVE | EXPIRED | REVOKED */
    @Column(nullable = false, length = 10)
    private String status = "ACTIVE";

    @Column(nullable = false)
    private LocalDateTime issuedAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private int downloadCount = 0;

    @Column(nullable = false)
    private int maxDownloads;

    public Long getId()                       { return id; }
    public Long getRightsTermsId()            { return rightsTermsId; }
    public void setRightsTermsId(Long v)      { rightsTermsId = v; }
    public Long getAssetId()                  { return assetId; }
    public void setAssetId(Long v)            { assetId = v; }
    public Long getBuyerId()                  { return buyerId; }
    public void setBuyerId(Long v)            { buyerId = v; }
    public String getStatus()                 { return status; }
    public void setStatus(String v)           { status = v; }
    public LocalDateTime getIssuedAt()        { return issuedAt; }
    public void setIssuedAt(LocalDateTime v)  { issuedAt = v; }
    public LocalDateTime getExpiresAt()       { return expiresAt; }
    public void setExpiresAt(LocalDateTime v) { expiresAt = v; }
    public int getDownloadCount()             { return downloadCount; }
    public void setDownloadCount(int v)       { downloadCount = v; }
    public int getMaxDownloads()              { return maxDownloads; }
    public void setMaxDownloads(int v)        { maxDownloads = v; }
}
