package doan.cuoiky.nhom1.shared.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Giới hạn số lần gọi API của mỗi IP: tối đa {@code capacity} lần trong {@code windowSeconds} giây
 * gần nhất, vượt quá thì trả về HTTP 429. Chưa đặt {@code capacity} thì chưa giới hạn.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

  Type value() default Type.API;

  int capacity() default 0;

  int windowSeconds() default 3600;

  enum Type {
    OAUTH_CALLBACK,
    API,
    EXCEL,
    CUSTOM
  }
}
