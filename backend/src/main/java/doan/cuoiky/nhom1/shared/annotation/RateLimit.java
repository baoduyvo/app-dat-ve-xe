package doan.cuoiky.nhom1.shared.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

  Type value() default Type.API;

  int capacity() default 0;

  int refillTokens() default 0;

  int refillDuration() default 0;

  enum Type {
    OAUTH_CALLBACK,
    API,
    EXCEL,
    CUSTOM
  }
}
