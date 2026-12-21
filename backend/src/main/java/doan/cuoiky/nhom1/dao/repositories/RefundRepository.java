package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {

  List<Refund> findByBookingIdOrderByCreatedAtDesc(Long bookingId);

  List<Refund> findByRequestedByUserIdOrderByCreatedAtDesc(Long userId);

  Optional<Refund> findFirstByBookingIdAndStatusOrderByCreatedAtDesc(
      Long bookingId, RefundStatus status);

  List<Refund> findByStatus(RefundStatus status);

  List<Refund> findByStatusOrderByRequestedAtDesc(RefundStatus status);
}
