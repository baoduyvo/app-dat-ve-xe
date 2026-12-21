package doan.cuoiky.nhom1.services.points;

import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.repositories.DropoffPointRepository;
import doan.cuoiky.nhom1.dtos.mapper.points.DropOffPointMapper;
import doan.cuoiky.nhom1.dtos.mapper.route.RouteMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.HeaderPaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PageableData;
import doan.cuoiky.nhom1.dtos.reponse.points.DropoffPointReponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffUpdateRequestDTO;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import doan.cuoiky.nhom1.validator.DropoffPointValidation;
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
@Slf4j(topic = "DROP-OFF-POINT-SERVICE")
@RequiredArgsConstructor
public class DropoffPointServiceImpl implements DropoffPointService {

  private final DropoffPointRepository dropoffPointRepository;

  private final RouteMapper routeMapper;
  private final DropOffPointMapper dropOffPointMapper;

  private final RouteValidation routeValidation;
  private final DropoffPointValidation dropoffPointValidation;

  @Override
  @Transactional
  public BaseResponse<DropoffPointReponseDTO> create(
      Integer routeId, DropoffCreateRequestDTO request) {
    log.info("Create Drop Off Point By Route Id...!");
    Route route = routeValidation.validateRoute(routeId);

    DropoffPoint dropoff = dropOffPointMapper.toEntity(request);
    dropoff.setRoute(route);
    dropoffPointRepository.save(dropoff);

    return BaseResponse.<DropoffPointReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(dropOffPointMapper.toDto(dropoff))
        .build();
  }

  @Override
  public BaseResponse<DropoffPointReponseDTO> getById(Integer id) {
    log.info("Get Drop Off Point By Id...!");
    DropoffPoint dropoff = dropoffPointValidation.validateDropoffPoint(id);
    return BaseResponse.<DropoffPointReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(dropOffPointMapper.toDto(dropoff))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<DropoffPointReponseDTO> update(Integer id, DropoffUpdateRequestDTO request) {
    log.info("Update Drop Off Point By Id...!");
    DropoffPoint dropoff = dropoffPointValidation.validateDropoffPoint(id);

    dropOffPointMapper.toEntity(dropoff, request);
    dropoffPointRepository.save(dropoff);

    return BaseResponse.<DropoffPointReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(dropOffPointMapper.toDto(dropoff))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<Void> delete(Integer id) {
    log.info("Delete Drop Off Point By Id...!");
    DropoffPoint dropoff = dropoffPointValidation.validateDropoffPoint(id);
    dropoff.markDeleted();
    dropoffPointRepository.save(dropoff);
    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.DELETE_SUCCESS)
        .data(null)
        .build();
  }

  @Override
  public BaseResponse<HeaderPaginationResult<RouteReponseDTO, DropoffPointReponseDTO>> list(
      Integer routeId, int page, int size) {
    log.info("Get List Drop Off Point By Route Id...!");
    Route route = routeValidation.validateRoute(routeId);
    RouteReponseDTO routeResponse = routeMapper.toDto(route);

    Pageable pageable = PageRequest.of(page, size, Sort.by("created_at").descending());

    Page<DropoffPoint> pageResult = dropoffPointRepository.findByRouteId(routeId, pageable);
    List<DropoffPointReponseDTO> data = dropOffPointMapper.toDtos(pageResult.getContent());

    PageableData pageableData =
        new PageableData(
            pageResult.getNumber(),
            pageResult.getSize(),
            (int) pageResult.getTotalElements(),
            pageResult.getTotalPages());

    return BaseResponse.<HeaderPaginationResult<RouteReponseDTO, DropoffPointReponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(HeaderPaginationResult.of(routeResponse, pageableData, data))
        .build();
  }
}
