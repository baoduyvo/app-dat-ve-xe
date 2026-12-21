package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.repositories.RouteRepository;
import doan.cuoiky.nhom1.shared.error.trip.RouteErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RouteValidation {
  private final RouteRepository routeRepository;

  public Route validateRoute(Integer id) {
    return routeRepository
        .findByRouteId(id)
        .orElseThrow(() -> new BusinessException(RouteErrorCode.ROUTE_NOT_FOUND.get()));
  }
}
