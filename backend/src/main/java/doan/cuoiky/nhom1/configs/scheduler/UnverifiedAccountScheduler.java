package doan.cuoiky.nhom1.configs.scheduler;

import doan.cuoiky.nhom1.dao.repositories.TokenRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRoleRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Xóa tài khoản khách đăng ký quá 7 ngày mà chưa xác thực, để email và số điện thoại dùng lại được
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class UnverifiedAccountScheduler {

  static final Duration RETENTION = Duration.ofDays(7);
  static final int BATCH_SIZE = 500;

  private final UserRepository userRepository;
  private final TokenRepository tokenRepository;
  private final UserRoleRepository userRoleRepository;

  /** Mặc định chạy đầu mỗi giờ; mỗi lần tối đa 500 tài khoản, phần còn lại để lần sau */
  @Scheduled(cron = "${app.unverified-account.cleanup-cron:0 0 * * * *}")
  @Transactional
  public void deleteExpiredAccounts() {
    Instant now = Instant.now();
    List<Long> ids =
        userRepository.lockExpiredUnverifiedClientIds(now.minus(RETENTION), now, BATCH_SIZE);
    if (ids.isEmpty()) {
      return;
    }

    // Không dùng userRepository.delete(user): User cascade xóa cả vé, hoàn tiền, đánh giá
    tokenRepository.deleteByUserIds(ids);
    userRoleRepository.deleteByUserIds(ids);
    int deleted = userRepository.deleteByIds(ids);
    log.info("Deleted {} accounts not verified within {} days", deleted, RETENTION.toDays());
  }
}
