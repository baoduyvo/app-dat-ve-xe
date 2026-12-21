package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.BookingApi;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.config.ApiExecutor;
import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.BookingStatus;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.OperatorBookingListResponseDTO;
import doan.cuoiky.webmvc.dtos.reponse.operator.booking.PageResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service("booking")
public class BookingService {

    private final BookingApi bookingApi;

    public BookingService() {
        this.bookingApi = APIClient
                .getClient()
                .create(BookingApi.class);
    }

    public BaseResponse<List<OperatorBookingListResponseDTO>> getOperatorBookings(
            BookingStatus status,
            LocalDate fromDate,
            LocalDate toDate,
            String keyword,
            Integer page,
            Integer size
    ) {
        try {
            String token = ApiExecutor.bearer();

            return ApiExecutor.execute(
                    bookingApi.getOperatorBookings(
                            token,
                            status,
                            fromDate != null ? fromDate.toString() : null,
                            toDate != null ? toDate.toString() : null,
                            keyword != null && !keyword.isBlank() ? keyword : null,
                            page != null && page >= 0 ? page : null,
                            size != null && size > 0 ? size : null
                    )
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }


}
