package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dtos.reponse.user.AdminDashboardProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminRepository extends JpaRepository<User, Long> {

  @Query(
      value =
          """
        SELECT
            -- Tổng người dùng
            (
                SELECT COUNT(*)
                FROM users u
                WHERE u.is_active = true
            ) AS totalUsers,

            -- Tổng nhà xe
            (
                SELECT COUNT(*)
                FROM operators o
                WHERE o.is_active = true
            ) AS totalOperators,

            -- Tổng tuyến xe
            (
                SELECT COUNT(*)
                FROM routes r
                WHERE r.is_active = true
            ) AS totalRoutes,

            -- Tổng vé đã bán
            (
                SELECT COUNT(*)
                FROM bookings b
                WHERE b.status IN ('PAID', 'COMPLETED')
            ) AS totalTicketsSold
        """,
      nativeQuery = true)
  AdminDashboardProjection getDashboardOverview();
}
