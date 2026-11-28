package soa.repository;

import soa.entity.DownloadAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DownloadAuditLogRepository extends JpaRepository<DownloadAuditLog, Long> {
    List<DownloadAuditLog> findByLicenseId(Long licenseId);
    List<DownloadAuditLog> findByBuyerId(Long buyerId);
}
