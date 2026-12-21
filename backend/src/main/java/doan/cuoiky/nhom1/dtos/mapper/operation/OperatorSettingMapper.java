package doan.cuoiky.nhom1.dtos.mapper.operation;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group2.OperatorSetting;
import doan.cuoiky.nhom1.dao.entities.shared.Address;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorSettingResponseDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorSettingsCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorSettingsUpdateRequestDTO;
import java.util.List;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class)
public interface OperatorSettingMapper
    extends EntityMapper<OperatorSettingResponseDTO, OperatorSetting> {

  @Override
  @Mapping(target = "setting.uuid", source = "uuid")
  @Mapping(target = "setting.id", source = "id")
  @Mapping(target = "setting.cancellationHoursBefore", source = "cancellationHoursBefore")
  @Mapping(target = "setting.refundPercentage", source = "refundPercentage")
  @Mapping(target = "setting.bookingBufferMinutes", source = "bookingBufferMinutes")
  @Mapping(target = "setting.commissionPercentage", source = "commissionPercentage")
  @Mapping(target = "setting.isAutoConfirmBooking", source = "isAutoConfirmBooking")
  @Mapping(target = "setting.isAllowSeatSelection", source = "isAllowSeatSelection")
  OperatorSettingResponseDTO toDto(OperatorSetting entity);

  @Override
  OperatorSetting toEntity(OperatorSettingResponseDTO dto);

  @Mapping(target = "operator", source = "operatorsId", qualifiedByName = "mapOperator")
  @Mapping(target = "cancellationHoursBefore", source = "cancellationHoursBefore")
  @Mapping(target = "refundPercentage", source = "refundPercentage")
  @Mapping(target = "bookingBufferMinutes", source = "bookingBufferMinutes")
  @Mapping(target = "commissionPercentage", source = "commissionPercentage")
  @Mapping(target = "isAutoConfirmBooking", source = "isAutoConfirmBooking")
  @Mapping(target = "isAllowSeatSelection", source = "isAllowSeatSelection")
  OperatorSetting toOperatorSetting(OperatorSettingsCreateRequestDTO dto);

  List<OperatorSettingResponseDTO.SettingResponse> toSettingResponseList(
      List<OperatorSetting> entities);

  @Mapping(target = "operator", ignore = true)
  @Mapping(target = "cancellationHoursBefore", source = "cancellationHoursBefore")
  @Mapping(target = "refundPercentage", source = "refundPercentage")
  @Mapping(target = "bookingBufferMinutes", source = "bookingBufferMinutes")
  @Mapping(target = "commissionPercentage", source = "commissionPercentage")
  @Mapping(target = "isAutoConfirmBooking", source = "isAutoConfirmBooking")
  @Mapping(target = "isAllowSeatSelection", source = "isAllowSeatSelection")
  void toOperatorSetting(
      @MappingTarget OperatorSetting entity, OperatorSettingsUpdateRequestDTO dto);

  @Named("mapOperator")
  default Operator mapOperatorId(Integer operatorId) {
    if (operatorId == null) return null;
    Operator operator = new Operator();
    operator.setId(Long.valueOf(operatorId));
    return operator;
  }

  default Address map(String value) {
    if (value == null) return null;
    return Address.builder().address(value).build();
  }

  default String map(Address address) {
    return address != null ? address.getAddress() : null;
  }
}
