package doan.cuoiky.nhom1.facade.home;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.RouteRepository;
import doan.cuoiky.nhom1.dao.repositories.TicketRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.reponse.admin.AdminDashboardOverviewDTO;
import doan.cuoiky.nhom1.services.user.UserService;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

class DashboardFacadeTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock RouteRepository routeRepository;
  @Mock OperatorRepository operatorRepository;
  @Mock TicketRepository ticketRepository;
  @Mock UserService userService;
  @InjectMocks DashboardFacade facade;

  @Test
  void countsEverything() {
    ReflectionTestUtils.setField(facade, "userRepository", userRepository);
    when(userRepository.count()).thenReturn(1L);
    when(operatorRepository.count()).thenReturn(2L);
    when(routeRepository.count()).thenReturn(3L);
    when(ticketRepository.count()).thenReturn(4L);
    assertThat(facade.getAdminDashboardOverview().getData())
        .isEqualTo(new AdminDashboardOverviewDTO(1L, 2L, 3L, 4L));
  }
}
