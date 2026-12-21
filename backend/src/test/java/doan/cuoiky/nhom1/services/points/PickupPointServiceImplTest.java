package doan.cuoiky.nhom1.services.points;

import static doan.cuoiky.nhom1.support.TestFixtures.route;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.repositories.PickupPointRepository;
import doan.cuoiky.nhom1.dtos.mapper.points.PickupPointMapper;
import doan.cuoiky.nhom1.dtos.mapper.route.RouteMapper;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointUpdateRequestDTO;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.PickupPointValidation;
import doan.cuoiky.nhom1.validator.RouteValidation;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class PickupPointServiceImplTest extends MockitoTestBase {
  @Mock PickupPointRepository repository;
  @Mock RouteValidation routeValidation;
  @Mock PickupPointValidation validation;
  @Spy RouteMapper routeMapper = Mappers.getMapper(RouteMapper.class);
  @Spy PickupPointMapper mapper = Mappers.getMapper(PickupPointMapper.class);
  @InjectMocks PickupPointServiceImpl service;

  private final PickupPoint point = PickupPoint.builder().id(1L).locationName("Ben xe").build();

  @Test
  void createBelongsToRoute() {
    Route route = route(10);
    when(routeValidation.validateRoute(10)).thenReturn(route);
    PickupPointCreateRequestDTO request = new PickupPointCreateRequestDTO();
    request.setLocationName("Nga tu Ga");
    var data = service.create(10, request).getData();
    assertThat(data.getPickup().getLocationName()).isEqualTo("Nga tu Ga");
    ArgumentCaptor<PickupPoint> saved = ArgumentCaptor.forClass(PickupPoint.class);
    verify(repository).save(saved.capture());
    assertThat(saved.getValue().getRoute()).isSameAs(route);
  }

  @Test
  void getUpdateDelete() {
    when(validation.validatePickupPoint(1)).thenReturn(point);
    assertThat(service.getById(1).getData().getPickup().getId()).isEqualTo(1L);

    PickupPointUpdateRequestDTO request = new PickupPointUpdateRequestDTO();
    request.setLocationName("Moi");
    assertThat(service.update(1, request).getData().getPickup().getLocationName()).isEqualTo("Moi");

    service.delete(1);
    assertThat(point.isDeleted()).isTrue();
    verify(repository, times(2)).save(point);
  }

  @Test
  void listIncludesRouteHeader() {
    when(routeValidation.validateRoute(10)).thenReturn(route(10));
    when(repository.findByRouteId(eq(10), any()))
        .thenReturn(new PageImpl<>(List.of(point), PageRequest.of(0, 10), 1));
    var result = service.list(10, 0, 10).getData();
    assertThat(result.getContext().getRoute().getId()).isEqualTo(10L);
    assertThat(result.getData().getData()).hasSize(1);
  }
}
