package soa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")           // "order" is a reserved SQL keyword — use "orders"
public class Order {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long buyerId;

    @Column(nullable = false)
    private Long assetId;

    private Long rightsTermsId;

    /** Price captured at order creation time. */
    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    /** PENDING → CONFIRMED | CANCELLED | FAILED */
    @Column(nullable = false, length = 12)
    private String status = "PENDING";

    /** Populated after successful license issuance (on CONFIRMED). */
    private Long licenseId;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Long getId()                       { return id; }
    public Long getBuyerId()                  { return buyerId; }
    public void setBuyerId(Long v)            { buyerId = v; }
    public Long getAssetId()                  { return assetId; }
    public void setAssetId(Long v)            { assetId = v; }
    public Long getRightsTermsId()            { return rightsTermsId; }
    public void setRightsTermsId(Long v)      { rightsTermsId = v; }
    public BigDecimal getAmount()             { return amount; }
    public void setAmount(BigDecimal v)       { amount = v; }
    public String getStatus()                 { return status; }
    public void setStatus(String v)           { status = v; }
    public Long getLicenseId()                { return licenseId; }
    public void setLicenseId(Long v)          { licenseId = v; }
    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
    public LocalDateTime getUpdatedAt()       { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v) { updatedAt = v; }
}
