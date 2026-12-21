package doan.cuoiky.nhom1.shared.enums.payment;

public enum RefundStatus {
  PENDING, // Waiting for admin approval
  APPROVED, // Approved by admin, processing refund
  REJECTED, // Rejected by admin
  COMPLETED, // Refund successfully completed
  FAILED // Refund processing failed
}
