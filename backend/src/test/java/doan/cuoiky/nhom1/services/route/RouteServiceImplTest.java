package doan.cuoiky.nhom1.services.route;

import static doan.cuoiky.nhom1.support.TestFixtures.route;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.repositories.RouteRepository;
import doan.cuoiky.nhom1.dtos.mapper.route.RouteMapper;
import doan.cuoiky.nhom1.dtos.reponse.route.ProvinceProjection;
import doan.cuoiky.nhom1.dtos.request.route.RouteCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteUpdateRequestDTO;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.RouteValidation;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class RouteServiceImplTest extends MockitoTestBase {
  @Mock RouteRepository repository;
  @Mock RouteValidation validation;
  @Spy RouteMapper mapper = Mappers.getMapper(RouteMapper.class);
  @InjectMocks RouteServiceImpl service;

  private final Route route = route(10);

  @Test
  void create() {
    RouteCreateRequestDTO request = new RouteCreateRequestDTO();
    request.setName("Hue - Da Nang");
    assertThat(service.create(request).getData().getRoute().getName()).isEqualTo("Hue - Da Nang");
    verify(repository).save(any(Route.class));
  }

  @Test
  void getUpdateDelete() {
    when(validation.validateRoute(10)).thenReturn(route);
    when(repository.save(route)).thenReturn(route);
    assertThat(service.getById(10).getData().getRoute().getId()).isEqualTo(10L);

    RouteUpdateRequestDTO request = new RouteUpdateRequestDTO();
    request.setName("Ten moi");
    assertThat(service.update(10, request).getData().getRoute().getName()).isEqualTo("Ten moi");

    service.delete(10);
    assertThat(route.isDeleted()).isTrue();
  }

  @Test
  void list() {
    when(repository.findAll(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(route), PageRequest.of(0, 10), 1));
    assertThat(service.list(0, 10).getData().getData()).hasSize(1);
  }

  @Test
  void searchProvinces() {
    when(repository.searchFromProvinceRoutes("sai")).thenReturn(List.of(route));
    when(repository.searchToProvinceRoutes("da")).thenReturn(List.of(route));
    assertThat(service.getsFromProvince("sai").getData())
        .extracting("locationName")
        .containsExactly("Sai Gon");
    assertThat(service.getsToProvince("da").getData())
        .extracting("locationName")
        .containsExactly("Da Lat");
  }

  @Test
  void popularProvinces() {
    ProvinceProjection province = mock(ProvinceProjection.class);
    when(province.getProvince()).thenReturn("Hue");
    when(repository.searchProvincesIsPopular()).thenReturn(List.of(province));
    assertThat(service.getsProvincePopular().getData())
        .extracting("province")
        .containsExactly("Hue");
  }
}
