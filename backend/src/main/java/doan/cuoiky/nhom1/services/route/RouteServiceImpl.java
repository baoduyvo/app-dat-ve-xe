package doan.cuoiky.nhom1.services.route;

import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.repositories.RouteRepository;
import doan.cuoiky.nhom1.dtos.mapper.route.RouteMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.SearchLocationResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PageableData;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteUpdateRequestDTO;
import doan.cuoiky.nhom1.shared.constant.LogConst;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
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
@Slf4j(topic = "ROUTE-SERVICE")
@RequiredArgsConstructor
public class RouteServiceImpl implements RouteService {

  private final RouteRepository routeRepository;
  private final RouteMapper routeMapper;

  private final RouteValidation routeValidation;

  @Override
  @Transactional
  public BaseResponse<RouteReponseDTO> create(RouteCreateRequestDTO request) {
    log.info("[{}] | {} |}", LogConst.CREATE, MessageConst.CREATE_SUCCESS);
    Route route = routeMapper.toEntity(request);
    routeRepository.save(route);
    return BaseResponse.<RouteReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(routeMapper.toDto(route))
        .build();
  }

  @Override
  public BaseResponse<RouteReponseDTO> getById(Integer id) {
    log.info("Route GetById ...!");
    Route route = routeValidation.validateRoute(id);
    return BaseResponse.<RouteReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(routeMapper.toDto(route))
        .build();
  }

  @Override
  public BaseResponse<PaginationResult<RouteReponseDTO>> list(int page, int size) {
    log.info("[{}] | {} | page={}, size={}", LogConst.LIST, MessageConst.GET_SUCCESS, page, size);
    Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
    Page<Route> pageResult = routeRepository.findAll(pageable);

    List<RouteReponseDTO> data = routeMapper.toDtos(pageResult.getContent());

    PageableData pageableData =
        new PageableData(
            pageResult.getNumber(),
            pageResult.getSize(),
            (int) pageResult.getTotalElements(),
            pageResult.getTotalPages());

    return BaseResponse.<PaginationResult<RouteReponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(new PaginationResult<>(pageableData, data))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<Void> delete(Integer id) {
    log.info("Route delete By Id ...!");
    Route route = routeValidation.validateRoute(id);
    route.markDeleted();
    routeRepository.save(route);
    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.DELETE_SUCCESS)
        .data(null)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<RouteReponseDTO> update(Integer id, RouteUpdateRequestDTO request) {
    log.info("Route update By Id ...!");
    Route route = routeValidation.validateRoute(id);
    routeMapper.toEntity(route, request);
    route = routeRepository.save(route);
    return BaseResponse.<RouteReponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(routeMapper.toDto(route))
        .build();
  }

  @Override
  public BaseResponse<List<SearchLocationResponse>> getsFromProvince(String keyword) {

    log.info("Get list of provinces from routes ...!");

    var provinces = routeRepository.searchFromProvinceRoutes(keyword);
    var data = provinces.stream().map(routeMapper::toFromProvinceSearchLocation).toList();

    return BaseResponse.<List<SearchLocationResponse>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(data)
        .build();
  }

  @Override
  public BaseResponse<List<SearchLocationResponse>> getsToProvince(String keyword) {

    log.info("Get list of provinces to routes ...!");

    var provinces = routeRepository.searchToProvinceRoutes(keyword);
    var data = provinces.stream().map(routeMapper::toToProvinceSearchLocation).toList();

    return BaseResponse.<List<SearchLocationResponse>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(data)
        .build();
  }

  @Override
  public BaseResponse<List<RouteReponseDTO.NameProvinceResponse>> getsProvincePopular() {
    log.info("Get list of provinces popular routes ...!");
    var provinces = routeRepository.searchProvincesIsPopular();
    return BaseResponse.<List<RouteReponseDTO.NameProvinceResponse>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(routeMapper.toProvinceDtoList(provinces))
        .build();
  }
}
