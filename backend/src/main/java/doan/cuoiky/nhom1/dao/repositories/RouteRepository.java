package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dtos.reponse.route.ProvinceProjection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RouteRepository
    extends JpaRepository<Route, Long>, JpaSpecificationExecutor<Route> {

  @Query("""
      SELECT r
      FROM Route r
      WHERE r.id = :routeId
      """)
  Optional<Route> findByRouteId(@Param("routeId") Integer routeId);

  @Query(
      """
      SELECT r
      FROM Route r
      WHERE r.isActive = true
        AND r.isDeleted = false
        AND (
             :keyword IS NULL
             OR :keyword = ''
             OR LOWER(r.fromProvince) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        AND r.id IN (
            SELECT MIN(r2.id)
            FROM Route r2
            WHERE r2.isActive = true
              AND r2.isDeleted = false
            GROUP BY r2.fromProvince
        )
      ORDER BY r.fromProvince
      """)
  List<Route> searchFromProvinceRoutes(@Param("keyword") String keyword);

  @Query(
      """
      SELECT r
      FROM Route r
      WHERE r.isActive = true
        AND r.isDeleted = false
        AND (
             :keyword IS NULL
             OR :keyword = ''
             OR LOWER(r.toProvince) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        AND r.id IN (
            SELECT MIN(r2.id)
            FROM Route r2
            WHERE r2.isActive = true
              AND r2.isDeleted = false
            GROUP BY r2.toProvince
        )
      ORDER BY r.toProvince
      """)
  List<Route> searchToProvinceRoutes(@Param("keyword") String keyword);

  @Query(
      value =
          """
      SELECT
         MIN(r.id) AS id,
         r.to_province AS province
      FROM routes r
      WHERE r.is_active = TRUE
        AND r.is_deleted = FALSE
        AND r.is_popular = TRUE
      GROUP BY r.to_province
      """,
      nativeQuery = true)
  List<ProvinceProjection> searchProvincesIsPopular();

  /** Find routes by IDs with trips, operators, and bookings eagerly loaded */
  @Query(
      """
      SELECT DISTINCT r
      FROM Route r
      LEFT JOIN FETCH r.trips t
      WHERE r.id IN :ids
      """)
  List<Route> findByIdsWithRelations(@Param("ids") List<Long> ids);
}
