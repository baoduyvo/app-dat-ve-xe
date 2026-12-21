package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group1.Token;
import doan.cuoiky.nhom1.shared.enums.auth.TokenType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
  Optional<Token> findByTokenValue(String token);

  Optional<Token> findByTokenValueAndType(String tokenValue, TokenType type);

  Optional<Token> findByUserUuidAndType(UUID uuid, TokenType type);

  @Modifying
  @Transactional
  @Query(
      "UPDATE Token t SET t.isDeleted = true, t.isRevoked = true WHERE t.tokenValue = :tokenValue")
  void revokeByTokenValue(@Param("tokenValue") String tokenValue);

  @Modifying
  @Query(
      "UPDATE Token t SET t.isRevoked = true "
          + "WHERE t.user.uuid = :uuid "
          + "AND t.isRevoked = false "
          + "AND t.type = 'REFRESH_TOKEN'")
  int revokeAllActiveRefreshTokensByUserUuid(@Param("uuid") UUID uuid);

  @Modifying
  @Query(
      "UPDATE Token t SET t.isRevoked = true "
          + "WHERE t.user.uuid = :uuid "
          + "AND t.type = :type "
          + "AND t.isRevoked = false")
  void revokeAllByUserUuidAndType(@Param("uuid") UUID uuid, @Param("type") TokenType type);

  @Modifying
  @Query("DELETE FROM Token t WHERE t.user.id IN :userIds")
  int deleteByUserIds(@Param("userIds") List<Long> userIds);
}
