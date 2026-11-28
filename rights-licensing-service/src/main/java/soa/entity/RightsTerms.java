package soa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rights_terms")
public class RightsTerms {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long assetId;

    /** Verified via Feign call to asset-catalog-service at creation time. */
    @Column(nullable = false)
    private Long creatorId;

    /** e.g. PERSONAL, COMMERCIAL, EXCLUSIVE */
    @Column(nullable = false, length = 30)
    private String licenseType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int validityDays;

    @Column(nullable = false)
    private int maxDownloads;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Long getId()                     { return id; }
    public Long getAssetId()                { return assetId; }
    public void setAssetId(Long v)          { assetId = v; }
    public Long getCreatorId()              { return creatorId; }
    public void setCreatorId(Long v)        { creatorId = v; }
    public String getLicenseType()          { return licenseType; }
    public void setLicenseType(String v)    { licenseType = v; }
    public BigDecimal getPrice()            { return price; }
    public void setPrice(BigDecimal v)      { price = v; }
    public int getValidityDays()            { return validityDays; }
    public void setValidityDays(int v)      { validityDays = v; }
    public int getMaxDownloads()            { return maxDownloads; }
    public void setMaxDownloads(int v)      { maxDownloads = v; }
    public LocalDateTime getCreatedAt()     { return createdAt; }
    public void setCreatedAt(LocalDateTime v){ createdAt = v; }
}
