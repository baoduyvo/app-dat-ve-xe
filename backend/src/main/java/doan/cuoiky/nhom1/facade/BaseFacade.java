package doan.cuoiky.nhom1.facade;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.shared.util.SecurityUtils;
import java.util.UUID;

public abstract class BaseFacade {

  /** Lớp con nhận UserRepository qua constructor rồi cung cấp lại ở đây. */
  protected abstract UserRepository getUserRepository();

  protected User getCurrentUser() {
    String email =
        SecurityUtils.getCurrentUserLogin()
            .orElseThrow(() -> new BusinessException(AuthErrorCode.AUTH_INVALID.get()));

    return getUserRepository()
        .findByEmail(email)
        .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND.get()));
  }

  protected UUID getCurrentUserUuid() {
    return getCurrentUser().getUuid();
  }
}
