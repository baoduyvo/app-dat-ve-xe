package doan.cuoiky.nhom1.facade.home;

import doan.cuoiky.nhom1.dao.repositories.*;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.admin.AdminDashboardOverviewDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.user.UserService;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class DashboardFacade extends BaseFacade {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final RouteRepository routeRepository;
  private final OperatorRepository operatorRepository;
  private final TicketRepository ticketRepository;

  private final UserService userService;

  @Transactional
  public BaseResponse<AdminDashboardOverviewDTO> getAdminDashboardOverview() {

    AdminDashboardOverviewDTO dto =
        new AdminDashboardOverviewDTO(
            userRepository.count(),
            operatorRepository.count(),
            routeRepository.count(),
            ticketRepository.count());

    return BaseResponse.<AdminDashboardOverviewDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(dto)
        .build();
  }
}
