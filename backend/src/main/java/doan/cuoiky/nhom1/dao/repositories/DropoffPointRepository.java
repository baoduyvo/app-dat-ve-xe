package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DropoffPointRepository extends JpaRepository<DropoffPoint, Long> {
  @Query(
      value =
          """
                                SELECT d.*
                                FROM dropoff_points d
                                WHERE d.routes_id = :routeId
                                ORDER BY d.created_at DESC
                            """,
      countQuery =
          """
                                SELECT COUNT(*)
                                FROM dropoff_points d
                                WHERE d.routes_id = :routeId
                            """,
      nativeQuery = true)
  Page<DropoffPoint> findByRouteId(@Param("routeId") Integer routeId, Pageable pageable);
}
