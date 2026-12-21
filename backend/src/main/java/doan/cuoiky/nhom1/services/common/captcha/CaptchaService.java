package doan.cuoiky.nhom1.services.common.captcha;

public interface CaptchaService {

  boolean isEnabled();

  /** Báo lỗi nếu khách chưa vượt qua CAPTCHA, hoặc không kiểm tra được với nhà cung cấp. */
  void verify(String captchaToken);
}
