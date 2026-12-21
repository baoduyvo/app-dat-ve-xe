package doan.cuoiky.nhom1.facade.refund;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.refund.RefundDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.request.refund.RefundProcessDTO;
import doan.cuoiky.nhom1.dtos.request.refund.RefundRequestDTO;
import java.util.List;

public interface RefundFacade {

  BaseResponse<RefundDetailResponseDTO> requestRefund(Long bookingId, RefundRequestDTO requestDTO);

  BaseResponse<RefundDetailResponseDTO> processRefund(
      Long refundId, RefundProcessDTO processDTO, String clientIp);

  BaseResponse<RefundDetailResponseDTO> getRefundDetail(Long refundId);

  BaseResponse<List<RefundDetailResponseDTO>> getRefundsByBooking(Long bookingId);

  BaseResponse<List<RefundDetailResponseDTO>> getUserRefunds();
}
