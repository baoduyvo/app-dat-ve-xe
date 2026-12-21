package doan.cuoiky.nhom1.shared.temp;

public enum AuthProviderEnum {
  FACEBOOK,
  GOOGLE;

  public static AuthProviderEnum fromString(String provider) {
    if (provider == null) {
      throw new IllegalArgumentException("Provider cannot be null");
    }
    return switch (provider.toUpperCase()) {
      case "GOOGLE" -> GOOGLE;
      case "FACEBOOK" -> FACEBOOK;
      default -> throw new IllegalArgumentException("Unsupported provider: " + provider);
    };
  }
}
