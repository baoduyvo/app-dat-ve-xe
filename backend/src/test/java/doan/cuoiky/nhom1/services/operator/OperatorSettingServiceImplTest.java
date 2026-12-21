package doan.cuoiky.nhom1.services.operator;

import static doan.cuoiky.nhom1.support.TestFixtures.operator;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group2.OperatorSetting;
import doan.cuoiky.nhom1.dao.repositories.OperatorSettingRepository;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorSettingMapper;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorSettingsCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorSettingsUpdateRequestDTO;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.OperationValidation;
import doan.cuoiky.nhom1.validator.OperatorSettingValidation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

class OperatorSettingServiceImplTest extends MockitoTestBase {
  @Mock OperatorSettingRepository repository;
  @Mock OperationValidation operationValidation;
  @Mock OperatorSettingValidation settingValidation;
  @Spy OperatorSettingMapper settingMapper = Mappers.getMapper(OperatorSettingMapper.class);
  @Spy OperatorMapper operatorMapper = Mappers.getMapper(OperatorMapper.class);
  @InjectMocks OperatorSettingServiceImpl service;

  private final OperatorSetting setting =
      OperatorSetting.builder().id(1L).operator(operator(20)).cancellationHoursBefore(6).build();

  @Test
  void create() {
    when(operationValidation.validateAndGet(20L)).thenReturn(operator(20));
    var dto =
        service.create(
            OperatorSettingsCreateRequestDTO.builder()
                .operatorsId(20)
                .cancellationHoursBefore(12)
                .build());
    assertThat(dto.getSetting().getCancellationHoursBefore()).isEqualTo(12);
    assertThat(dto.getOperator().getId()).isEqualTo(20L);
    verify(repository).save(any(OperatorSetting.class));
  }

  @Test
  void getUpdateDelete() {
    when(settingValidation.validateOperatorSettingId(1)).thenReturn(setting);
    assertThat(service.getById(1, 20).getSetting().getCancellationHoursBefore()).isEqualTo(6);

    var updated =
        service.update(
            1, 20, OperatorSettingsUpdateRequestDTO.builder().cancellationHoursBefore(24).build());
    assertThat(updated.getSetting().getCancellationHoursBefore()).isEqualTo(24);
    assertThat(updated.getOperator().getId()).isEqualTo(20L);

    service.delete(1, 20);
    verify(repository).delete(setting);
  }
}
