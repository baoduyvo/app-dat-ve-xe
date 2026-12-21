package doan.cuoiky.nhom1.services.common.email;

public record VerificationEmailEvent(String email, String fullName, String otp) {

  /** Không in mã OTP ra log. */
  @Override
  public String toString() {
    return "VerificationEmailEvent[email=" + email + "]";
  }
}
