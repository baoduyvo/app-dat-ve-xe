package doan.cuoiky.nhom1.shared.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LogConst {
  public static final String CREATE = "CREATE";
  public static final String UPDATE = "UPDATE";
  public static final String DELETE = "DELETE";
  public static final String GET = "GET";
  public static final String LIST = "LIST";
  public static final String LOGIN = "LOGIN";
  public static final String LOGOUT = "LOGOUT";
  /* ========= FORMAT ========= */
  public static final String INFO_FORMAT = "[{}] | {} | {}";

  public static final String ERROR_FORMAT = "[{}] | {} | cause={}";

  public static final String SIMPLE_FORMAT = "[{}] | {}";

  /* ========= COMMON CONTEXT ========= */
  public static final String PAGE_CONTEXT = "page={}, size={}";

  public static final String ID_CONTEXT = "id={}";

  public static final String USER_CONTEXT = "userId={}";

  public static final String EMAIL_CONTEXT = "email={}";
}
