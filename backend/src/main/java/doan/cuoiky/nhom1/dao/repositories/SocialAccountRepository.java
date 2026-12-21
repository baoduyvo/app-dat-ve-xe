package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group1.UserSocialAccount;
import doan.cuoiky.nhom1.shared.enums.auth.SocialProvider;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SocialAccountRepository extends JpaRepository<UserSocialAccount, Long> {
  Optional<UserSocialAccount> findByProviderAndProviderUserId(
      SocialProvider provider, String providerUserId);

  Optional<UserSocialAccount> findByUserAndProvider(User user, SocialProvider provider);

  @Query("SELECT sa FROM UserSocialAccount sa WHERE sa.user.uuid = :userUuid")
  List<UserSocialAccount> findByUserUuid(@Param("userUuid") UUID userUuid);

  long countByUser_Uuid(UUID userUuid);
}
