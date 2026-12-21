package doan.cuoiky.nhom1.shared.util;

import java.util.Locale;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmailUtils {

  /** Bỏ khoảng trắng hai đầu và chuyển về chữ thường: A@x.com và a@x.com là cùng một email */
  public static String normalize(String email) {
    return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
  }
}
