package doan.cuoiky.nhom1.configs.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.repositories.TokenRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRoleRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UnverifiedAccountSchedulerTest {
  @Mock UserRepository userRepository;
  @Mock TokenRepository tokenRepository;
  @Mock UserRoleRepository userRoleRepository;
  @InjectMocks UnverifiedAccountScheduler scheduler;

  @Test
  void deletesTokensAndRolesBeforeAccounts() {
    List<Long> ids = List.of(7L, 8L);
    when(userRepository.lockExpiredUnverifiedClientIds(any(), any(), eq(500))).thenReturn(ids);
    scheduler.deleteExpiredAccounts();
    InOrder order = inOrder(tokenRepository, userRoleRepository, userRepository);
    order.verify(tokenRepository).deleteByUserIds(ids);
    order.verify(userRoleRepository).deleteByUserIds(ids);
    order.verify(userRepository).deleteByIds(ids);
  }

  @Test
  void looksForAccountsOlderThanSevenDays() {
    scheduler.deleteExpiredAccounts();
    ArgumentCaptor<Instant> before = ArgumentCaptor.forClass(Instant.class);
    ArgumentCaptor<Instant> now = ArgumentCaptor.forClass(Instant.class);
    verify(userRepository).lockExpiredUnverifiedClientIds(before.capture(), now.capture(), eq(500));
    assertThat(now.getValue()).isCloseTo(Instant.now(), within(1, ChronoUnit.MINUTES));
    assertThat(before.getValue()).isEqualTo(now.getValue().minus(7, ChronoUnit.DAYS));
  }

  @Test
  void doesNothingWhenNoAccountExpired() {
    when(userRepository.lockExpiredUnverifiedClientIds(any(), any(), eq(500)))
        .thenReturn(List.of());
    scheduler.deleteExpiredAccounts();
    verifyNoInteractions(tokenRepository, userRoleRepository);
    verifyNoMoreInteractions(userRepository);
  }
}
