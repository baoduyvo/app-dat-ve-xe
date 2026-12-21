package doan.cuoiky.nhom1.shared.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RegexPattern {
  public static final String EMAIL = "^[A-Za-z0-9._-]+@[A-Za-z0-9]+\\.[A-Za-z]{2,10}$";

  /** 10 số, bắt đầu bằng 0 */
  public static final String PHONE = "^0[0-9]{9}$";

  /** Mật khẩu mới: tối thiểu 8 ký tự, có chữ hoa, chữ thường và số */
  public static final String PASSWORD = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$";

  public static final String OTP = "^\\d{6}$";
}
