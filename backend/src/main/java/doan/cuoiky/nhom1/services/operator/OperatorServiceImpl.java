package doan.cuoiky.nhom1.services.operator;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group2.OperatorSetting;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.OperatorSettingRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.VehicleRepository;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorSettingMapper;
import doan.cuoiky.nhom1.dtos.mapper.trip.TripMapper;
import doan.cuoiky.nhom1.dtos.mapper.vehicle.VehicleMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorRevenueProjection;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PageableData;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorUpdateRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.shared.constant.LogConst;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import doan.cuoiky.nhom1.shared.enums.operator.OperatorStatus;
import doan.cuoiky.nhom1.shared.error.operator.OperatorErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.validator.OperationValidation;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Component
@Slf4j(topic = "OPERATOR-SERVICE")
@RequiredArgsConstructor
public class OperatorServiceImpl extends BaseFacade implements OperatorService {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final OperatorRepository operatorRepository;
  private final OperatorSettingRepository operatorSettingRepository;
  private final VehicleRepository vehicleRepository;
  private final TripRepository tripRepository;

  private final OperatorMapper operatorMapper;
  private final OperatorSettingMapper operatorSettingMapper;
  private final VehicleMapper vehicleMapper;
  private final TripMapper tripMapper;

  private final OperationValidation operationValidation;

  @Override
  @Transactional
  public BaseResponse<OperatorResponseDTO> register(
      OperatorCreateRequestDTO request, MultipartFile file) {
    log.info("[{}] | {} | Request", LogConst.CREATE, MessageConst.CREATE_SUCCESS);
    Operator operator = getCurrentUser().getOperator();
    operatorMapper.updateOperator(operator, request);
    operator.setIsActive(false);
    operator.setVerificationStatus(String.valueOf(OperatorStatus.PENDING));
    operatorRepository.save(operator);

    return BaseResponse.<OperatorResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(operatorMapper.toDto(operator))
        .build();
  }

  @Override
  public BaseResponse<OperatorResponseDTO> getById(Long id) {
    log.info("Operator find by id ...!");
    Operator operator = operationValidation.validateAndGet(id);
    return BaseResponse.<OperatorResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(operatorMapper.toDto(operator))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<OperatorResponseDTO> updateVerifyOperator(Long id) {
    log.info("[{}] | {} | id: {}", LogConst.UPDATE, MessageConst.UPDATE_SUCCESS, id);
    Operator operator = operationValidation.validateAndGet(id);
    operator.setIsActive(true);
    operator.setVerificationStatus(OperatorStatus.APPROVED.name());
    operatorRepository.save(operator);
    return BaseResponse.<OperatorResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(operatorMapper.toDto(operator))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<OperatorResponseDTO> update(Long id, OperatorUpdateRequestDTO request) {
    log.info("Operator update by id: {}", id);

    Operator operator = operationValidation.validateAndGet(id);

    operator = operatorMapper.toOperator(request, operator);

    operatorRepository.save(operator);

    return BaseResponse.<OperatorResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(operatorMapper.toDto(operator))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<Void> delete(Long id) {
    log.info("Operator delete by id: {}", id);
    Operator operator = operationValidation.validateAndGet(id);
    operator.setDeleted(true);
    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.DELETE_SUCCESS)
        .data(null)
        .build();
  }

  @Override
  public BaseResponse<PaginationResult<OperatorResponseDTO>> list(int page, int size) {
    log.info("[{}] | {} | page={}, size={}", LogConst.LIST, MessageConst.GET_SUCCESS, page, size);
    Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
    Page<Operator> pageResult = operatorRepository.findAll(pageable);

    List<OperatorResponseDTO> data = operatorMapper.toDtos(pageResult.getContent());

    PageableData pageableData =
        new PageableData(
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalPages(),
            pageResult.getTotalElements());

    return BaseResponse.<PaginationResult<OperatorResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(new PaginationResult<>(pageableData, data))
        .build();
  }

  @Override
  public BaseResponse<OperatorResponseDTO.OperatorSettingsResponse> getSettingsById(Long id) {
    log.info("List Operator Settings Result ...!");
    Operator operator = operationValidation.validateAndGet(id);
    List<OperatorSetting> operatorSettings =
        operatorSettingRepository.findByOperatorSettingOperatorId(id);
    OperatorResponseDTO.OperatorSettingsResponse response =
        new OperatorResponseDTO.OperatorSettingsResponse();
    response.setOperator(operatorMapper.toOperatorResponse(operator));
    response.setSettings(operatorSettingMapper.toSettingResponseList(operatorSettings));
    return BaseResponse.<OperatorResponseDTO.OperatorSettingsResponse>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(response)
        .build();
  }

  @Override
  public BaseResponse<OperatorResponseDTO.VehiclesResponse> getVehicles() {
    log.info("List Vehicles Result ...!");
    Operator operator = getCurrentUser().getOperator();
    List<Vehicle> vehicles = vehicleRepository.findByVehicleOperatorId(operator.getId());
    OperatorResponseDTO.VehiclesResponse response = new OperatorResponseDTO.VehiclesResponse();
    response.setOperator(operatorMapper.toOperatorResponse(operator));
    response.setVehicles(vehicleMapper.toVehicles(vehicles));
    return BaseResponse.<OperatorResponseDTO.VehiclesResponse>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(response)
        .build();
  }

  @Override
  public BaseResponse<OperatorResponseDTO.TripsResponse> getTrips() {
    log.info("List Trips Result ...!");
    Operator operator = getCurrentUser().getOperator();
    List<Trip> trips = tripRepository.findByTripOperatorId(operator.getId());
    OperatorResponseDTO.TripsResponse response = new OperatorResponseDTO.TripsResponse();
    response.setOperator(operatorMapper.toOperatorResponse(operator));
    response.setTrips(tripMapper.toVehicles(trips));
    return BaseResponse.<OperatorResponseDTO.TripsResponse>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(response)
        .build();
  }

  @Override
  public BaseResponse<OperatorResponseDTO.OperatorRevenueResponseDTO> getDashboardOverview() {
    log.info("Operator find by user id ...!");
    User currentUser = getCurrentUser();
    Operator operator = operationValidation.validateUserIdAndGet(currentUser.getId());
    OperatorRevenueProjection projection = operatorRepository.getRevenue(operator.getId());
    if (projection == null) {
      OperatorResponseDTO.OperatorRevenueResponseDTO empty =
          new OperatorResponseDTO.OperatorRevenueResponseDTO();

      empty.setTotalRevenue(BigDecimal.ZERO);
      empty.setTotalTripsToday(0L);
      empty.setTotalTicketsBookedToday(0L);
      empty.setActiveVehicles(0L);
      empty.setStatDate(LocalDate.now());

      return BaseResponse.<OperatorResponseDTO.OperatorRevenueResponseDTO>builder()
          .status(HttpStatus.OK.value())
          .message(MessageConst.GET_SUCCESS)
          .data(empty)
          .build();
    }
    return BaseResponse.<OperatorResponseDTO.OperatorRevenueResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(operatorMapper.toDto(projection))
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public Operator getOperatorOrThrow(Long operatorId) {
    return operatorRepository
        .findById(operatorId)
        .orElseThrow(() -> new BusinessException(OperatorErrorCode.OPERATOR_NOT_FOUND.get()));
  }

  @Override
  @Transactional(readOnly = true)
  public Operator getOperatorByUserIdOrThrow(Long userId) {
    return operatorRepository
        .findByUserId(userId)
        .orElseThrow(() -> new BusinessException(OperatorErrorCode.OPERATOR_NOT_FOUND.get()));
  }
}
