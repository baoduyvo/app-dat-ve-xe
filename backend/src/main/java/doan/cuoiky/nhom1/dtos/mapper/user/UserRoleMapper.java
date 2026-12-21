package doan.cuoiky.nhom1.dtos.mapper.user;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group1.UserRole;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.user.UserResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class)
public interface UserRoleMapper extends EntityMapper<UserResponseDTO, User> {
  @Override
  User toEntity(UserResponseDTO dto);

  @Override
  UserResponseDTO toDto(User user);

  @Mapping(target = "id", ignore = true)
  @Mapping(source = "user", target = "user")
  @Mapping(source = "role", target = "role")
  @Mapping(target = "assignedAt", expression = "java(java.time.Instant.now())")
  UserRole toUserRole(User user, Role role);
}
