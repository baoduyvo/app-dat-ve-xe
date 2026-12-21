part of 'my_booking_bloc.dart';

enum MyBookingStatus { initial, loading, success, failure }

enum MyBookingDetailStatus { initial, loading, success, failure }

enum CancelBookingStatus { initial, loading, success, failure }

enum CancellationFeeStatus { initial, loading, success, failure }

class MyBookingState extends Equatable {
  final MyBookingStatus status;
  final String errorMessage;
  final int indexTab;

  final List<MyBookingResponse> bookings;
  final MyBookingFilterRequest currentFilter;

  final MyBookingDetailStatus detailStatus;
  final MyBookingResponse bookingDetail;

  final CancelBookingStatus cancelStatus;
  final CancelBookingResponse cancelResponse;

  final CancellationFeeStatus feeStatus;
  final CancellationFeeResponse feeResponse;

  const MyBookingState({
    this.status = MyBookingStatus.initial,
    this.errorMessage = '',
    this.indexTab = 0,
    this.bookings = const [],
    this.currentFilter = MyBookingFilterRequest.empty,
    this.detailStatus = MyBookingDetailStatus.initial,
    this.bookingDetail = MyBookingResponse.empty,
    this.cancelStatus = CancelBookingStatus.initial,
    this.cancelResponse = CancelBookingResponse.empty,
    this.feeStatus = CancellationFeeStatus.initial,
    this.feeResponse = CancellationFeeResponse.empty,
  });

  MyBookingState copyWith({
    MyBookingStatus? status,
    String? errorMessage,
    int? indexTab,
    List<MyBookingResponse>? bookings,
    MyBookingFilterRequest? currentFilter,
    MyBookingDetailStatus? detailStatus,
    MyBookingResponse? bookingDetail,
    CancelBookingStatus? cancelStatus,
    CancelBookingResponse? cancelResponse,
    CancellationFeeStatus? feeStatus,
    CancellationFeeResponse? feeResponse,
  }) {
    return MyBookingState(
      status: status ?? this.status,
      errorMessage: errorMessage ?? this.errorMessage,
      indexTab: indexTab ?? this.indexTab,
      bookings: bookings ?? this.bookings,
      currentFilter: currentFilter ?? this.currentFilter,
      detailStatus: detailStatus ?? this.detailStatus,
      bookingDetail: bookingDetail ?? this.bookingDetail,
      cancelStatus: cancelStatus ?? this.cancelStatus,
      cancelResponse: cancelResponse ?? this.cancelResponse,
      feeStatus: feeStatus ?? this.feeStatus,
      feeResponse: feeResponse ?? this.feeResponse,
    );
  }

  @override
  List<Object?> get props => [
    status,
    indexTab,
    errorMessage,
    bookings,
    currentFilter,
    detailStatus,
    bookingDetail,
    cancelStatus,
    cancelResponse,
    feeStatus,
    feeResponse,
  ];
}
