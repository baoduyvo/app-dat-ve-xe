package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserValidation {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public void validateEmail(String email) {
    if (userRepository.existsByEmail(email))
      throw new BusinessException(UserErrorCode.EMAIL_NOT_VERIFIED.get());
  }

  public void validateCurrentPassword(User user, String currentPassword) {
    if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
      throw new BusinessException(UserErrorCode.PASSWORD_INCORRECT.get());
    }
  }

  public void validatePhone(String phone) {
    if (userRepository.existsByPhoneNumber(phone))
      throw new BusinessException(UserErrorCode.PHONE_NOT_VERIFIED.get());
  }

  public User validateAndGetUserByEmail(String email) {
    return userRepository
        .findUserByEmail(email)
        .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND.get()));
  }

  public User validateAndGetUserByUuid(UUID uuid) {
    return userRepository
        .findByUuid(uuid)
        .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND.get()));
  }

  public void validateUserIsEmailIsActiveIsDeleted(User user) {

    if (Boolean.FALSE.equals(user.isEmailVerified())) {
      throw new BusinessException(UserErrorCode.EMAIL_NOT_VERIFIED.get());
    }

    if (Boolean.FALSE.equals(user.getIsActive())) {
      throw new BusinessException(UserErrorCode.USER_INACTIVE.get());
    }

    if (Boolean.TRUE.equals(user.isDeleted())) {
      throw new BusinessException(UserErrorCode.USER_INACTIVE.get());
    }
  }

  public void validateAccount(String phone) {
    if (userRepository.existsByPhoneNumber(phone))
      throw new BusinessException(UserErrorCode.PHONE_NOT_VERIFIED.get());
  }
}
