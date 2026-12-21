package doan.cuoiky.nhom1.services.points;

import static doan.cuoiky.nhom1.support.TestFixtures.route;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.repositories.DropoffPointRepository;
import doan.cuoiky.nhom1.dtos.mapper.points.DropOffPointMapper;
import doan.cuoiky.nhom1.dtos.mapper.route.RouteMapper;
import doan.cuoiky.nhom1.dtos.request.points.DropoffCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffUpdateRequestDTO;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.DropoffPointValidation;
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

class DropoffPointServiceImplTest extends MockitoTestBase {
  @Mock DropoffPointRepository repository;
  @Mock RouteValidation routeValidation;
  @Mock DropoffPointValidation validation;
  @Spy RouteMapper routeMapper = Mappers.getMapper(RouteMapper.class);
  @Spy DropOffPointMapper mapper = Mappers.getMapper(DropOffPointMapper.class);
  @InjectMocks DropoffPointServiceImpl service;

  private final DropoffPoint point = DropoffPoint.builder().id(1L).locationName("Ben xe").build();

  @Test
  void createBelongsToRoute() {
    Route route = route(10);
    when(routeValidation.validateRoute(10)).thenReturn(route);
    DropoffCreateRequestDTO request = new DropoffCreateRequestDTO();
    request.setLocationName("Cho Da Lat");
    var data = service.create(10, request).getData();
    assertThat(data.getDropoff().getLocationName()).isEqualTo("Cho Da Lat");
    ArgumentCaptor<DropoffPoint> saved = ArgumentCaptor.forClass(DropoffPoint.class);
    verify(repository).save(saved.capture());
    assertThat(saved.getValue().getRoute()).isSameAs(route);
  }

  @Test
  void getUpdateDelete() {
    when(validation.validateDropoffPoint(1)).thenReturn(point);
    assertThat(service.getById(1).getData().getDropoff().getId()).isEqualTo(1L);

    DropoffUpdateRequestDTO request = new DropoffUpdateRequestDTO();
    request.setLocationName("Moi");
    assertThat(service.update(1, request).getData().getDropoff().getLocationName())
        .isEqualTo("Moi");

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
