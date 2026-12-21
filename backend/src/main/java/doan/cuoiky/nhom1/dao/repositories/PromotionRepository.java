package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

  Optional<Promotion> findByCodeAndActiveTrue(String code);

  @Query(
      "SELECT p FROM Promotion p "
          + "WHERE p.active = true "
          + "AND p.validFrom <= :now "
          + "AND p.validTo >= :now "
          + "AND (p.usageLimit IS NULL OR p.usedCount < p.usageLimit)")
  List<Promotion> findActivePromotions(@Param("now") Instant now);

  @Query(
      "SELECT COUNT(bp) FROM BookingPromotion bp "
          + "WHERE bp.promotion.id = :promotionId "
          + "AND bp.booking.user.id = :userId")
  Long countUserUsage(@Param("promotionId") Long promotionId, @Param("userId") Long userId);

  @Modifying
  @Query(
      """
  UPDATE Promotion p
  SET p.usedCount = p.usedCount + 1
  WHERE p.id = :id
    AND (p.usageLimit IS NULL OR p.usedCount < p.usageLimit)
""")
  int incrementUsedCountIfAvailable(@Param("id") Long id);
}
