package doan.cuoiky.nhom1.services.vehicle;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group4.SeatLayoutTemplate;
import doan.cuoiky.nhom1.dao.entities.group4.SeatTemplate;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.repositories.SeatLayoutTemplateRepository;
import doan.cuoiky.nhom1.dao.repositories.SeatRepository;
import doan.cuoiky.nhom1.dao.repositories.SeatTemplateRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.VehicleRepository;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.seat.SeatMapper;
import doan.cuoiky.nhom1.dtos.mapper.vehicle.VehicleMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.vehicle.VehicleReponseDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleUpdateRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import doan.cuoiky.nhom1.shared.error.operator.VehicleErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.validator.VehicleValidation;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@Slf4j(topic = "VEHICLE-SERVICE")
@RequiredArgsConstructor
public class VehicleServiceImpl extends BaseFacade implements VehicleService {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final VehicleRepository vehicleRepository;
  private final SeatRepository seatRepository;
  private final SeatLayoutTemplateRepository seatLayoutTemplateRepository;
  private final SeatTemplateRepository seatTemplateRepository;

  private final VehicleMapper vehicleMapper;
  private final OperatorMapper operatorMapper;
  private final SeatMapper seatMapper;

  private final VehicleValidation vehicleValidation;

  @Override
  @Transactional
  public BaseResponse<VehicleReponseDTO> create(VehicleCreateRequestDTO request) {
    log.info("Vehicle create ...!");
    Operator operator = getCurrentUser().getOperator();

    SeatLayoutTemplate seatLayoutTemplate =
        seatLayoutTemplateRepository
            .findById(request.getOptionId())
            .orElseThrow(
                () -> new BusinessException(VehicleErrorCode.VEHICLE_OPTION_NOT_FOUND.get()));

    Vehicle vehicle = vehicleMapper.toEntity(request);
    vehicle.setFloorCount(seatLayoutTemplate.getFloorCount());
    vehicle.setTotalSeats(seatLayoutTemplate.getTotalSeats());
    vehicle.setOperator(operator);
    vehicleRepository.save(vehicle);

    List<SeatTemplate> templates = seatTemplateRepository.findAllByLayoutId(request.getOptionId());
    templates.forEach(template -> seatRepository.save(seatMapper.toEntity(template, vehicle)));

    VehicleReponseDTO vehicleReponseDTO = vehicleMapper.toDto(vehicle);
    vehicleReponseDTO.setOperator(operatorMapper.toOperatorResponse(operator));

    return BaseResponse.<VehicleReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(vehicleReponseDTO)
        .build();
  }

  @Override
  public BaseResponse<VehicleReponseDTO> getByIdForOperator(Long id) {
    log.info("Vehicle Service get by id and op id ...!");
    Operator operator = getCurrentUser().getOperator();
    Vehicle vehicle = vehicleValidation.validateVehicleForOperator(id, operator.getId());

    VehicleReponseDTO vehicleReponseDTO = vehicleMapper.toDto(vehicle);
    vehicleReponseDTO.setOperator(operatorMapper.toOperatorResponse(vehicle.getOperator()));

    return BaseResponse.<VehicleReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(vehicleReponseDTO)
        .build();
  }

  @Override
  public BaseResponse<VehicleReponseDTO> getById(Long id) {
    log.info("Vehicle Service get by id ...!");
    Vehicle vehicle = vehicleValidation.validateVehicle(id);

    VehicleReponseDTO vehicleReponseDTO = vehicleMapper.toDto(vehicle);
    vehicleReponseDTO.setOperator(operatorMapper.toOperatorResponse(vehicle.getOperator()));

    return BaseResponse.<VehicleReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(vehicleReponseDTO)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<VehicleReponseDTO> update(Long id, VehicleUpdateRequestDTO request) {
    log.info("Vehicle Service update by id and op id ...!");
    Operator operator = getCurrentUser().getOperator();
    Vehicle vehicle = vehicleValidation.validateVehicleForOperator(id, operator.getId());
    vehicleMapper.toEntity(vehicle, request);
    vehicleRepository.save(vehicle);

    VehicleReponseDTO vehicleReponseDTO = vehicleMapper.toDto(vehicle);
    vehicleReponseDTO.setOperator(operatorMapper.toOperatorResponse(vehicle.getOperator()));

    return BaseResponse.<VehicleReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(vehicleReponseDTO)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<Void> delete(Long id) {
    log.info("Vehicle Service delete by id and op id ...!");
    Operator operator = getCurrentUser().getOperator();
    Vehicle vehicle = vehicleValidation.validateVehicleForOperator(id, operator.getId());
    vehicle.setActive(false);
    vehicle.markDeleted();
    vehicleRepository.save(vehicle);
    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(null)
        .build();
  }

  @Override
  public BaseResponse<List<SeatLayoutTemplate>> options() {
    log.info("Vehicle Service choose options ...!");
    return BaseResponse.<List<SeatLayoutTemplate>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(seatLayoutTemplateRepository.findAll())
        .build();
  }
}
