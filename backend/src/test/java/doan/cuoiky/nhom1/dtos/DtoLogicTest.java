package doan.cuoiky.nhom1.dtos;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.MessageCode;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PageableData;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentCallbackResponseDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import doan.cuoiky.nhom1.shared.error.common.ApiSubError;
import doan.cuoiky.nhom1.shared.error.common.ApiValidationError;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

class DtoLogicTest {

  @Test
  void baseResponseFactories() {
    PageableData paging = new PageableData(0, 10, 1, 1);
    List<ApiSubError> errors = List.of(new ApiValidationError<>("f", "m"));
    assertThat(BaseResponse.success().getStatus()).isEqualTo(200);
    assertThat(BaseResponse.success("d").getData()).isEqualTo("d");
    assertThat(BaseResponse.success("d", "m").getMessage()).isEqualTo("m");
    assertThat(BaseResponse.successWithPagination("d", paging).getPagination()).isSameAs(paging);
    assertThat(BaseResponse.error("m").getStatus()).isEqualTo(400);
    assertThat(BaseResponse.error(404, "m").getStatus()).isEqualTo(404);
    assertThat(BaseResponse.error("E1", "m", errors).getErrorCode()).isEqualTo("E1");
    assertThat(BaseResponse.error(409, "E1", "m", errors).getErrors()).isEqualTo(errors);
    assertThat(BaseResponse.error(409, "E1", "m", errors).getTimestamp()).isNotNull();
  }

  @Test
  void pageNumberStartsFromOne() {
    PageableData paging = new PageableData(0, 10, 3, 25);
    assertThat(paging.getPageNumber()).isEqualTo(1);
    paging.setPageNumber(4).setPageSize(20).setTotalPage(5).setTotalRecord(99);
    assertThat(paging.getPageNumber()).isEqualTo(5);
    assertThat(paging.getPageSize()).isEqualTo(20);
    assertThat(paging.getTotalPage()).isEqualTo(5);
    assertThat(paging.getTotalRecord()).isEqualTo(99);
  }

  @Test
  void filterRequestPaging() {
    TripSearchRequestDTO request = new TripSearchRequestDTO();
    request.setPage(3);
    request.setSize(5);
    request.setOrders(new LinkedHashMap<>(Map.of("basePrice", "DESC")));
    assertThat(request.pageable())
        .isEqualTo(
            PageRequest.of(
                2, 5, Sort.by(Sort.Order.desc("basePrice"), Sort.Order.desc("createdAt"))));
    request.setOrders(Map.of("basePrice", "ASC"));
    assertThat(request.pageable().getSort().getOrderFor("basePrice").isAscending()).isTrue();
    assertThat(request.pageableWithoutSort().getSort().isSorted()).isFalse();
  }

  @Test
  void paymentCallbackStates() {
    assertThat(PaymentCallbackResponseDTO.successAlreadyProcessed().isSuccess()).isTrue();
    assertThat(PaymentCallbackResponseDTO.successAlreadyProcessed().isValid()).isTrue();
    assertThat(PaymentCallbackResponseDTO.invalidSignature().isSuccess()).isFalse();
    assertThat(PaymentCallbackResponseDTO.invalidSignature().isValid()).isFalse();
  }

  @Test
  void messageCodeFromHttpStatus() {
    MessageCode code = new MessageCode(HttpStatus.NOT_FOUND);
    assertThat(code.getCode()).isEqualTo(404);
    assertThat(code.getMessage()).isEqualTo("Not Found");
  }
}
