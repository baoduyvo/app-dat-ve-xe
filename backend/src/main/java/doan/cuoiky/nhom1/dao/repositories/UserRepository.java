package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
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
}
