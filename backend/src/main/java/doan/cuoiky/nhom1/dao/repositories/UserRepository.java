package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

  /** Không phân biệt chữ hoa, chữ thường */
  @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)")
  Optional<User> findByEmail(@Param("email") String email);

  Optional<User> findByPhoneNumber(String phoneNumber);

  boolean existsByPhoneNumber(String phoneNumber);

  boolean existsByPhoneNumberIsNotNullAndPhoneNumber(String phoneNumber);

  Optional<User> findByUuid(UUID uuid);

  @Query(
      """
         SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END
         FROM User u
         WHERE LOWER(u.email) = LOWER(:email)
    """)
  boolean existsByEmail(@Param("email") String email);

  @Query("""
        SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)
    """)
  Optional<User> findUserByEmail(@Param("email") String email);

  @Query(
      """
        SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.phoneNumber = :phone
    """)
  boolean existsByPhone(@Param("phone") String phone);

  @Query("""
       SELECT u FROM User u WHERE u.phoneNumber = :phone
    """)
  Optional<User> findUserByPhone(@Param("phone") String phone);

  /**
   * Tài khoản khách chưa xác thực, tạo trước {@code createdBefore} và chưa có dữ liệu nào. Bỏ qua
   * tài khoản còn mã xác thực hiệu lực. Khóa các dòng tìm được để không xóa nhầm người đang xác
   * thực
   */
  @Query(
      nativeQuery = true,
      value =
          """
          SELECT u.user_id
          FROM users u
          WHERE u.is_email_verified = FALSE
            AND u.is_phone_verified = FALSE
            AND u.created_at < :createdBefore
            AND NOT EXISTS (SELECT 1 FROM user_roles ur JOIN roles r ON r.role_id = ur.role_id
                            WHERE ur.user_id = u.user_id AND UPPER(r.role_name) <> 'CLIENT')
            AND NOT EXISTS (SELECT 1 FROM tokens t
                            WHERE t.user_id = u.user_id AND t.token_type = 'EMAIL_VERIFICATION'
                              AND t.is_revoked = FALSE AND t.expires_at > :now)
            AND NOT EXISTS (SELECT 1 FROM user_roles x WHERE x.assigned_by = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM user_social_accounts x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM operators x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM drivers x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM seat_instances x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM bookings x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM refunds x
                            WHERE x.requested_by = u.user_id OR x.processed_by = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM tickets x WHERE x.checked_in_by = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM user_loyalty x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM reviews x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM notifications x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM audit_logs x WHERE x.user_id = u.user_id)
            AND NOT EXISTS (SELECT 1 FROM system_settings x WHERE x.user_id = u.user_id)
          ORDER BY u.user_id
          LIMIT :limit
          FOR UPDATE OF u SKIP LOCKED
          """)
  List<Long> lockExpiredUnverifiedClientIds(
      @Param("createdBefore") Instant createdBefore,
      @Param("now") Instant now,
      @Param("limit") int limit);

  @Modifying
  @Query("DELETE FROM User u WHERE u.id IN :ids")
  int deleteByIds(@Param("ids") List<Long> ids);
}
