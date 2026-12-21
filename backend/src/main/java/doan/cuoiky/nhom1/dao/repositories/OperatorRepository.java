package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorRevenueProjection;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OperatorRepository
    extends JpaRepository<Operator, Long>, JpaSpecificationExecutor<Operator> {

  @Query(
      """
                        SELECT CASE WHEN COUNT(o) > 0 THEN TRUE ELSE FALSE END
                        FROM Operator o
                        WHERE o.name = :name
                    """)
  boolean existsByName(@Param("name") String name);

  @Query(
      """
                        SELECT CASE WHEN COUNT(o) > 0 THEN TRUE ELSE FALSE END
                        FROM Operator o
                        WHERE LOWER(o.slug) = LOWER(:slug)
                    """)
  boolean existsBySlug(@Param("slug") String slug);

  @Query(
      """
                        SELECT o
                        FROM Operator o
                        WHERE o.id = :id
                    """)
  Optional<Operator> findOperatorById(@Param("id") Long id);

  @Query(
      """
                        SELECT o
                        FROM Operator o
                        WHERE o.user.id = :userId
                    """)
  Optional<Operator> findOperatorByUserId(@Param("userId") Long userId);

  @Query(
      """
                       SELECT o FROM Operator o WHERE LOWER(o.name) LIKE LOWER(CONCAT('%', :name, '%'))
                    """)
  Page<Operator> searchByName(@Param("name") String name, Pageable pageable);

  @Query(
      value =
          """
                              SELECT
                                  CURRENT_DATE AS statDate,

                                  -- Tổng doanh thu hôm nay
                                  (
                                      SELECT COALESCE(SUM(t.base_price), 0)
                                      FROM trips t
                                      WHERE t.operators_id = :operatorId
                                        AND t.departure_time >= (CURRENT_DATE AT TIME ZONE 'Asia/Ho_Chi_Minh')
                                        AND t.departure_time <  (CURRENT_DATE AT TIME ZONE 'Asia/Ho_Chi_Minh') + INTERVAL '1 day'
                                  ) AS totalRevenue,

                                  -- Tổng số chuyến hôm nay
                                  (
                                      SELECT COUNT(DISTINCT t.trips_id)
                                      FROM trips t
                                      WHERE t.operators_id = :operatorId
                                        AND t.departure_time >= (CURRENT_DATE AT TIME ZONE 'Asia/Ho_Chi_Minh')
                                        AND t.departure_time <  (CURRENT_DATE AT TIME ZONE 'Asia/Ho_Chi_Minh') + INTERVAL '1 day'
                                  ) AS totalTripsToday,

                                  -- Tổng vé đặt hôm nay
                                  (
                                      SELECT COUNT(b.bookings_id)
                                      FROM bookings b
                                      JOIN trips t ON b.trips_id = t.trips_id
                                      WHERE t.operators_id = :operatorId
                                        AND b.created_at >= (CURRENT_DATE AT TIME ZONE 'Asia/Ho_Chi_Minh')
                                        AND b.created_at <  (CURRENT_DATE AT TIME ZONE 'Asia/Ho_Chi_Minh') + INTERVAL '1 day'
                                  ) AS totalTicketsBookedToday,

                                  -- Xe đang hoạt động
                                  (
                                      SELECT COUNT(v.vehicles_id)
                                      FROM vehicles v
                                      WHERE v.operators_id = :operatorId
                                        AND v.active = TRUE
                                  ) AS activeVehicles;

                            """,
      nativeQuery = true)
  OperatorRevenueProjection getRevenue(@Param("operatorId") Long operatorId);

  Optional<Operator> findByUserId(Long userId);

  @Query("SELECT o FROM Operator o WHERE o.user.id = :userId")
  Optional<Operator> findByUserIdWithDetails(@Param("userId") Long userId);
}
