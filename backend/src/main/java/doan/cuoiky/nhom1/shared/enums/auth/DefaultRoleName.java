package doan.cuoiky.nhom1.shared.enums.auth;

public enum DefaultRoleName {
  ADMIN,
  OPERATOR,
  CLIENT,
  DRIVER;

  public String asLowerCase() {
    return this.name().toLowerCase();
  }

  public String asUpperCase() {
    return this.name();
  }

  public String asCapitalized() {
    String s = this.name().toLowerCase();
    return s.substring(0, 1).toUpperCase() + s.substring(1);
  }
}
