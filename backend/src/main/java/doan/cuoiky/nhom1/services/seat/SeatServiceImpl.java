package doan.cuoiky.nhom1.services.seat;

import doan.cuoiky.nhom1.dao.entities.group4.Seat;
import doan.cuoiky.nhom1.dao.repositories.SeatRepository;
import doan.cuoiky.nhom1.dtos.mapper.seat.SeatMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatReponseDTO;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@Slf4j(topic = "SEAT-SERVICE")
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

  private final SeatRepository seatRepository;
  private final SeatMapper seatMapper;

  @Override
  public BaseResponse<List<SeatReponseDTO>> getListSeatsByVehicleId(Long vehicleId) {
    log.info("Get Seats by Vehicle Id ....!");
    List<Seat> seats = seatRepository.getSeatsByVehicleId(vehicleId);
    return BaseResponse.<List<SeatReponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(seatMapper.toDtos(seats))
        .build();
  }
}
