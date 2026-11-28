package soa.repository;

import soa.entity.RightsTerms;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RightsTermsRepository extends JpaRepository<RightsTerms, Long> {
    List<RightsTerms> findByAssetId(Long assetId);
}
