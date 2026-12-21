package doan.cuoiky.nhom1.services.user;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group1.UserRole;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRoleRepository;
import doan.cuoiky.nhom1.dtos.mapper.user.UserMapper;
import doan.cuoiky.nhom1.dtos.mapper.user.UserRoleMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PageableData;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.user.BaseUserResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.UserResponseDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ChangePasswordRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.ProfileUpdateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.UserCreateRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.common.storage.CloudinaryService;
import doan.cuoiky.nhom1.shared.constant.LogConst;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.validator.RoleValidation;
import doan.cuoiky.nhom1.validator.UserValidation;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@Slf4j(topic = "USER-SERVICE")
@RequiredArgsConstructor
public class UserServiceImpl extends BaseFacade implements UserService {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final PasswordEncoder passwordEncoder;
  private final UserRoleRepository userRoleRepository;
  private final OperatorRepository operatorRepository;

  private final UserRoleMapper userRoleMapper;
  private final UserMapper userMapper;
  private final UserValidation userValidation;
  private final RoleValidation roleValidation;

  private final CloudinaryService cloudinaryService;

  @Override
  @Transactional
  public BaseResponse<BaseUserResponseDTO> getCurrentUserLogin() {
    User user = getCurrentUser();

    BaseUserResponseDTO data = userMapper.toBaseUserResponse(user);

    return BaseResponse.<BaseUserResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(data)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<Void> create(UserCreateRequestDTO request) {
    log.info("Create User ...!");
    userValidation.validateEmail(request.getEmail());
    userValidation.validatePhone(request.getPhone());
    if (request.getPassword() == null || request.getPassword().isEmpty())
      throw new BusinessException(UserErrorCode.PASSWORD_INCORRECT.get());

    String passwordHash = passwordEncoder.encode(request.getPassword());
    User user = userMapper.toUser(request, passwordHash);
    user.setEmailVerified(true);
    user.setIsActive(true);
    user.setOperator(null);
    userRepository.save(user);

    Role role = roleValidation.validateRole(request.getRole());
    UserRole userRole = userRoleMapper.toUserRole(user, role);
    userRoleRepository.save(userRole);

    if ("OPERATOR".equalsIgnoreCase(request.getRole())) {
      Operator operator = new Operator();
      operator.setEmail(user.getEmail());
      operator.setPhone(request.getPhone());
      operator.setUser(user);
      operatorRepository.save(operator);
    }
    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(null)
        .build();
  }

  @Override
  public BaseResponse<PaginationResult<UserResponseDTO.UserRolesResponse>> list(
      int page, int size) {
    log.info("[{}] | {} | page={}, size={}", LogConst.LIST, MessageConst.GET_SUCCESS, page, size);
    Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

    Page<User> pageResult = userRepository.findAll(pageable);
    List<UserResponseDTO.UserRolesResponse> data =
        userMapper.toUserRolesResponseList(pageResult.getContent());

    PageableData pageableData =
        new PageableData(
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalPages(),
            pageResult.getTotalElements());

    return BaseResponse.<PaginationResult<UserResponseDTO.UserRolesResponse>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(new PaginationResult<>(pageableData, data))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<BaseUserResponseDTO> updateProfile(ProfileUpdateRequestDTO request) {

    User user = getCurrentUser();
    User updatedUser = updateAndSaveProfile(user, request);

    BaseUserResponseDTO response = userMapper.toBaseUserResponse(updatedUser);

    return BaseResponse.<BaseUserResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(response)
        .build();
  }

  private User updateAndSaveProfile(User user, ProfileUpdateRequestDTO dto) {
    userMapper.updateProfileFromDto(dto, user);

    return userRepository.save(user);
  }

  @Override
  @Transactional
  public BaseResponse<BaseUserResponseDTO> updateAvatar(MultipartFile file) {
    log.info("Update Current user avatar by uuid...!");

    User user = getCurrentUser();

    String oldAvatarUrl = user.getAvatarUrl();
    if (oldAvatarUrl != null && !oldAvatarUrl.isBlank()) {
      try {
        cloudinaryService.deleteFileByUrl(oldAvatarUrl);
        log.info("🗑️ Deleted old avatar");
      } catch (Exception e) {
        log.warn("⚠️ Failed to delete old avatar: {}", e.getMessage());
      }
    }

    String avatarUrl = cloudinaryService.uploadAvatar(file, user.getId());
    user.setAvatarUrl(avatarUrl);

    userRepository.save(user);
    log.info("✅ Avatar updated successfully for user: {}", user.getId());

    return BaseResponse.<BaseUserResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(userMapper.toBaseUserResponse(user))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<BaseUserResponseDTO> updateOperatorLogoUrl(MultipartFile file) {
    log.info("Update Current user operator logo url by uuid...!");

    User user = getCurrentUser();
    Operator operator = user.getOperator();

    String oldLogoUrl = operator.getLogoUrl();
    if (oldLogoUrl != null && !oldLogoUrl.isBlank()) {
      try {
        cloudinaryService.deleteFileByUrl(oldLogoUrl);
        log.info("🗑️ Deleted old operator logo");
      } catch (Exception e) {
        log.warn("⚠️ Failed to delete old operator logo: {}", e.getMessage());
      }
    }

    String newLogoUrl = cloudinaryService.uploadAvatar(file, user.getId());

    operator.setLogoUrl(newLogoUrl);
    user.setAvatarUrl(newLogoUrl);

    operatorRepository.save(operator);
    userRepository.save(user);

    return BaseResponse.<BaseUserResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(userMapper.toBaseUserResponse(user))
        .build();
  }

  @Override
  public BaseResponse<BaseUserResponseDTO> changePassword(ChangePasswordRequestDTO request) {
    var user = getCurrentUser();

    // check new password
    if (!Objects.equals(request.getNewPassword(), request.getConfirmPassword())) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_PASSWORD_CONFIRM.get());
    }

    // check old password
    if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_OLD_PASSWORD.get());
    }

    // check new password same old password
    if (request.getOldPassword().equals(request.getNewPassword())) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_PASSWORD_SAME.get());
    }

    // update
    user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
    userRepository.save(user);

    return BaseResponse.<BaseUserResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(userMapper.toBaseUserResponse(user))
        .build();
  }
}
