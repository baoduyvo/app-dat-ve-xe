package doan.cuoiky.nhom1.facade;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.shared.util.SecurityUtils;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class BaseFacade {

  @Autowired protected UserRepository userRepository;

  protected User getCurrentUser() {
    String email =
        SecurityUtils.getCurrentUserLogin()
            .orElseThrow(() -> new BusinessException(AuthErrorCode.AUTH_INVALID.get()));

    return userRepository
        .findByEmail(email)
        .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND.get()));
  }

  protected UUID getCurrentUserUuid() {
    return getCurrentUser().getUuid();
  }
}
