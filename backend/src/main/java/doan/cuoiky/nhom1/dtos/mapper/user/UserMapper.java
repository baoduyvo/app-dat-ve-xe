package doan.cuoiky.nhom1.dtos.mapper.user;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.auth.RegisterResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.auth.VerifyEmailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.BaseUserResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.SocialUserResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.UserLoginResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.UserResponseDTO;
import doan.cuoiky.nhom1.dtos.request.auth.VerifyOTPRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.ProfileUpdateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.UserCreateRequestDTO;
import doan.cuoiky.nhom1.shared.util.StorageUtils;
import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(config = MapperConfig.class, imports = StorageUtils.class)
public interface UserMapper extends EntityMapper<UserResponseDTO, User> {

  @Override
  @Mapping(target = "user.userName", source = "userName")
  @Mapping(target = "user.id", source = "id")
  @Mapping(target = "user.email", source = "email")
  @Mapping(target = "user.fullName", source = "fullName")
  @Mapping(target = "user.phoneNumber", source = "phoneNumber")
  @Mapping(target = "user.isActive", source = "isActive")
  @Mapping(target = "user.uuid", source = "uuid")
  @Mapping(target = "user.avatarUrl", source = "avatarUrl")
  UserResponseDTO toDto(User user);

  @Mapping(
      target = "role",
      expression =
          "java(user.getRoles().stream().findFirst().map(doan.cuoiky.nhom1.dao.entities.group1.Role::getRoleName).orElse(null))")
  @Mapping(target = "avatarUrl", source = "avatarUrl")
  UserLoginResponseDTO toUserLoginResponse(User user);

  @Mapping(
      target = "role",
      expression =
          "java(user.getRoles().stream().findFirst().map(doan.cuoiky.nhom1.dao.entities.group1.Role::getRoleName).orElse(null))")
  @Mapping(target = "avatarUrl", source = "avatarUrl")
  BaseUserResponseDTO toBaseUserResponse(User user);

  @Mapping(target = "user.uuid", source = "uuid")
  @Mapping(target = "user.id", source = "id")
  @Mapping(target = "user.userName", source = "userName")
  @Mapping(target = "user.email", source = "email")
  @Mapping(target = "user.fullName", source = "fullName")
  @Mapping(target = "user.phoneNumber", source = "phoneNumber")
  @Mapping(target = "user.isActive", source = "isActive")
  @Mapping(
      target = "user.avatarUrl",
      expression = "java(StorageUtils.toImageUrl(user.getAvatarUrl()))")
  @Mapping(target = "roleName", expression = "java(extractRoleName(user))")
  UserResponseDTO.UserRolesResponse toUserRolesResponse(User user);

  List<UserResponseDTO.UserRolesResponse> toUserRolesResponseList(List<User> users);

  default String extractRoleName(User user) {
    if (user.getRoles() == null || user.getRoles().isEmpty()) {
      return null;
    }
    return user.getRoles().stream().map(Role::getRoleName).findFirst().orElse(null);
  }

  @Mapping(target = "phoneNumber", source = "request.phone")
  @Mapping(target = "passwordHash", expression = "java(hashPassword)")
  @Mapping(target = "email", source = "request.email")
  @Mapping(target = "fullName", source = "request.fullName")
  User toUser(UserCreateRequestDTO request, String hashPassword);

  RegisterResponseDTO toRegisterResponseDto(User user);

  @Mapping(target = "emailVerified", constant = "true")
  @Mapping(target = "accessToken", source = "accessToken")
  @Mapping(target = "refreshToken", source = "refreshToken")
  VerifyEmailResponseDTO toVerifyEmailResponseDTO(String accessToken, String refreshToken);

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "email", source = "email")
  @Mapping(
      target = "isEmailVerified",
      expression = "java(dto.getEmail() != null && !dto.getEmail().isEmpty())")
  @Mapping(target = "avatarUrl", source = "avatarUrl", defaultValue = "default.png")
  @Mapping(target = "isPhoneVerified", constant = "false")
  @Mapping(target = "isDeleted", constant = "false")
  @Mapping(target = "fullName", source = "name")
  User toUserFromSocialResponseDTO(SocialUserResponseDTO dto);

  @Mapping(target = "phoneNumber", expression = "java(dto.getPhoneNumber())")
  @Mapping(target = "isPhoneVerified", constant = "true")
  @Mapping(target = "email", source = "email")
  @Mapping(target = "isEmailVerified", constant = "false")
  @Mapping(target = "isDeleted", constant = "false")
  User toUserFromVerifyRequestOTP(VerifyOTPRequestDTO dto, String email);

  /** Update User from DTO */
  @BeanMapping(
      ignoreByDefault = true,
      nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "fullName", source = "fullName")
  @Mapping(target = "phoneNumber", source = "phoneNumber")
  void updateProfileFromDto(ProfileUpdateRequestDTO dto, @MappingTarget User user);
}
