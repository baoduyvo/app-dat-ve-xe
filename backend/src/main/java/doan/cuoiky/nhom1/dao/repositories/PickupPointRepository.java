package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PickupPointRepository extends JpaRepository<PickupPoint, Long> {

  @Query(
      value =
          """
                                SELECT p.*
                                FROM pickup_points p
                                WHERE p.routes_id = :routeId
                                ORDER BY p.created_at DESC
                            """,
      countQuery =
          """
                                SELECT COUNT(*)
                                FROM pickup_points p
                                WHERE p.routes_id = :routeId
                            """,
      nativeQuery = true)
  Page<PickupPoint> findByRouteId(@Param("routeId") Integer routeId, Pageable pageable);
}
