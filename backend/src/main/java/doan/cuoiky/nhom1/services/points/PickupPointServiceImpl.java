package doan.cuoiky.nhom1.services.points;

import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.repositories.PickupPointRepository;
import doan.cuoiky.nhom1.dtos.mapper.points.PickupPointMapper;
import doan.cuoiky.nhom1.dtos.mapper.route.RouteMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.HeaderPaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PageableData;
import doan.cuoiky.nhom1.dtos.reponse.points.PickupPointReponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointUpdateRequestDTO;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import doan.cuoiky.nhom1.validator.PickupPointValidation;
import doan.cuoiky.nhom1.validator.RouteValidation;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@Slf4j(topic = "PICK-UP-POINT-SERVICE")
@RequiredArgsConstructor
public class PickupPointServiceImpl implements PickupPointService {

  private final PickupPointRepository pickupPointRepository;

  private final RouteMapper routeMapper;
  private final PickupPointMapper pickupPointMapper;

  private final RouteValidation routeValidation;
  private final PickupPointValidation pickupPointValidation;

  @Override
  @Transactional
  public BaseResponse<PickupPointReponseDTO> create(
      Integer routeId, PickupPointCreateRequestDTO request) {
    log.info("Create Pickup Point By Route Id...!");
    Route route = routeValidation.validateRoute(routeId);

    PickupPoint pickup = pickupPointMapper.toEntity(request);
    pickup.setRoute(route);
    pickupPointRepository.save(pickup);

    return BaseResponse.<PickupPointReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(pickupPointMapper.toDto(pickup))
        .build();
  }

  @Override
  public BaseResponse<PickupPointReponseDTO> getById(Integer id) {
    log.info("Get Pickup Point By Id...!");
    PickupPoint pickup = pickupPointValidation.validatePickupPoint(id);
    return BaseResponse.<PickupPointReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(pickupPointMapper.toDto(pickup))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<PickupPointReponseDTO> update(
      Integer id, PickupPointUpdateRequestDTO request) {
    log.info("Update Pickup Point By Id...!");
    PickupPoint pickup = pickupPointValidation.validatePickupPoint(id);

    pickupPointMapper.toEntity(pickup, request);
    pickupPointRepository.save(pickup);

    return BaseResponse.<PickupPointReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(pickupPointMapper.toDto(pickup))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<Void> delete(Integer id) {
    log.info("Delete Pickup Point By Id...!");
    PickupPoint pickup = pickupPointValidation.validatePickupPoint(id);
    pickup.markDeleted();
    pickupPointRepository.save(pickup);
    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.DELETE_SUCCESS)
        .data(null)
        .build();
  }

  @Override
  public BaseResponse<HeaderPaginationResult<RouteReponseDTO, PickupPointReponseDTO>> list(
      Integer routeId, int page, int size) {
    log.info("Get List Pickup Point By Route Id...!");
    Route route = routeValidation.validateRoute(routeId);
    RouteReponseDTO routeResponse = routeMapper.toDto(route);

    Pageable pageable = PageRequest.of(page, size, Sort.by("created_at").descending());

    Page<PickupPoint> pageResult = pickupPointRepository.findByRouteId(routeId, pageable);
    List<PickupPointReponseDTO> data = pickupPointMapper.toDtos(pageResult.getContent());

    PageableData pageableData =
        new PageableData(
            pageResult.getNumber(),
            pageResult.getSize(),
            (int) pageResult.getTotalElements(),
            pageResult.getTotalPages());
    return BaseResponse.<HeaderPaginationResult<RouteReponseDTO, PickupPointReponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(HeaderPaginationResult.of(routeResponse, pageableData, data))
        .build();
  }
}
