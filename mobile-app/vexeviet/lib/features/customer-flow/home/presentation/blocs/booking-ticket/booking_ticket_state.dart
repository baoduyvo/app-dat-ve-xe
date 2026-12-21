part of 'booking_ticket_bloc.dart';

/// Community Applicant Flow State
/// =============================
enum BookingTicketStatus { initial, loading, success, failure }

enum HoldSeatsStatus { initial, loading, success, failure }

enum ReleaseSeatsStatus { initial, loading, success, failure }

enum GetTripDetailStatus { initial, loading, success, failure }

enum ActivePromotionsStatus { initial, loading, success, failure }

enum ValidatePromotionStatus { initial, loading, success, failure }

enum CreateBookingStatus { initial, loading, success, failure }

enum CreatePaymentUrlStatus { initial, loading, success, failure }

enum PaymentDetailStatus { initial, loading, success, failure }

class BookingTicketState extends Equatable {
  final BookingTicketStatus status;
  final String errorMessage;
  final bool isLoading;

  final SearchTripState searchTrip;
  final TripSeatsResponse tripSeats;

  final GetTripDetailStatus getTripDetailStatus;
  final HoldSeatsStatus holdSeatsStatus;

  final HoldSeatsResponse holdSeats;
  final ReleaseSeatsStatus releaseSeatsStatus;

  final List<PickupDropoffResponse> pickupPoints;
  final List<PickupDropoffResponse> dropoffPoints;

  final List<PromotionResponse> activePromotions;
  final ActivePromotionsStatus activePromotionsStatus;
  final ValidatePromotionResponse validatedPromotion;
  final ValidatePromotionStatus validatePromotionStatus;

  final CreateBookingStatus createBookingStatus;
  final BookingCreateResponse booking;

  final CreatePaymentUrlStatus createPaymentUrlStatus;
  final PaymentCreateUrlResponse paymentUrl;

  final PaymentDetailStatus paymentDetailStatus;
  final PaymentDetailResponse paymentDetail;

  final SeatStatusUpdateMessage? lastRealtimeUpdate;
  final SeatUpdateBatchMessage? lastBatchUpdate;

  const BookingTicketState({
    this.status = BookingTicketStatus.success,
    this.errorMessage = '',
    this.isLoading = false,
    this.searchTrip = const SearchTripState(),
    this.getTripDetailStatus = GetTripDetailStatus.initial,
    this.tripSeats = TripSeatsResponse.empty,
    this.holdSeatsStatus = HoldSeatsStatus.initial,
    this.holdSeats = HoldSeatsResponse.empty,
    this.releaseSeatsStatus = ReleaseSeatsStatus.initial,
    this.pickupPoints = const [],
    this.dropoffPoints = const [],

    this.activePromotions = const [],
    this.activePromotionsStatus = ActivePromotionsStatus.initial,
    this.validatedPromotion = ValidatePromotionResponse.empty,
    this.validatePromotionStatus = ValidatePromotionStatus.initial,

    this.createBookingStatus = CreateBookingStatus.initial,
    this.booking = BookingCreateResponse.empty,
    this.createPaymentUrlStatus = CreatePaymentUrlStatus.initial,
    this.paymentUrl = PaymentCreateUrlResponse.empty,
    this.paymentDetailStatus = PaymentDetailStatus.initial,
    this.paymentDetail = PaymentDetailResponse.empty,
    this.lastRealtimeUpdate = SeatStatusUpdateMessage.empty,
    this.lastBatchUpdate = SeatUpdateBatchMessage.empty,
  });

  BookingTicketState copyWith({
    BookingTicketStatus? status,
    String? errorMessage,
    bool? isLoading,
    int? indexTab,
    SearchTripState? searchTrip,
    GetTripDetailStatus? getTripDetailStatus,
    TripSeatsResponse? tripSeats,
    HoldSeatsStatus? holdSeatsStatus,
    HoldSeatsResponse? holdSeats,
    ReleaseSeatsStatus? releaseSeatsStatus,
    List<PickupDropoffResponse>? pickupPoints,
    List<PickupDropoffResponse>? dropoffPoints,
    ActivePromotionsStatus? activePromotionsStatus,
    List<PromotionResponse>? activePromotions,
    ValidatePromotionStatus? validatePromotionStatus,
    ValidatePromotionResponse? validatedPromotion,
    CreateBookingStatus? createBookingStatus,
    BookingCreateResponse? booking,
    CreatePaymentUrlStatus? createPaymentUrlStatus,
    PaymentCreateUrlResponse? paymentUrl,
    PaymentDetailStatus? paymentDetailStatus,
    PaymentDetailResponse? paymentDetail,
    SeatStatusUpdateMessage? lastRealtimeUpdate,
    SeatUpdateBatchMessage? lastBatchUpdate,
  }) {
    return BookingTicketState(
      status: status ?? this.status,
      errorMessage: errorMessage ?? this.errorMessage,
      isLoading: isLoading ?? this.isLoading,
      searchTrip: searchTrip ?? this.searchTrip,
      getTripDetailStatus: getTripDetailStatus ?? this.getTripDetailStatus,
      tripSeats: tripSeats ?? this.tripSeats,
      holdSeatsStatus: holdSeatsStatus ?? this.holdSeatsStatus,
      holdSeats: holdSeats ?? this.holdSeats,
      releaseSeatsStatus: releaseSeatsStatus ?? this.releaseSeatsStatus,
      pickupPoints: pickupPoints ?? this.pickupPoints,
      dropoffPoints: dropoffPoints ?? this.dropoffPoints,
      activePromotionsStatus:
          activePromotionsStatus ?? this.activePromotionsStatus,
      activePromotions: activePromotions ?? this.activePromotions,
      validatePromotionStatus:
          validatePromotionStatus ?? this.validatePromotionStatus,
      validatedPromotion: validatedPromotion ?? this.validatedPromotion,
      createBookingStatus: createBookingStatus ?? this.createBookingStatus,
      booking: booking ?? this.booking,
      createPaymentUrlStatus:
          createPaymentUrlStatus ?? this.createPaymentUrlStatus,
      paymentUrl: paymentUrl ?? this.paymentUrl,
      paymentDetailStatus: paymentDetailStatus ?? this.paymentDetailStatus,
      paymentDetail: paymentDetail ?? this.paymentDetail,
      lastRealtimeUpdate: lastRealtimeUpdate ?? this.lastRealtimeUpdate,
      lastBatchUpdate: lastBatchUpdate ?? this.lastBatchUpdate,
    );
  }

  @override
  List<Object?> get props => [
    status,
    errorMessage,
    isLoading,
    searchTrip,
    getTripDetailStatus,
    tripSeats,
    holdSeatsStatus,
    holdSeats,
    releaseSeatsStatus,
    pickupPoints,
    dropoffPoints,
    activePromotionsStatus,
    activePromotions,
    validatePromotionStatus,
    validatedPromotion,
    createBookingStatus,
    booking,
    createPaymentUrlStatus,
    paymentUrl,
    paymentDetailStatus,
    paymentDetail,
    lastRealtimeUpdate,
    lastBatchUpdate,
  ];
}

/// Search Location State
/// =============================

enum SearchTripResult { initial, loading, success, error }

class SearchTripState extends Equatable {
  final bool isSearching;
  final SearchTripResult result;
  final List<SearchLocationResponse> provinces;
  final List<TripSearchResponse> trips;
  final TripSearchResponse trip;

  const SearchTripState({
    this.isSearching = false,
    this.result = SearchTripResult.initial,
    this.provinces = const [],
    this.trips = const [],
    this.trip = TripSearchResponse.empty,
  });

  SearchTripState copyWith({
    bool? isSearching,
    SearchTripResult? result,
    List<SearchLocationResponse>? provinces,
    List<TripSearchResponse>? trips,
  }) {
    return SearchTripState(
      isSearching: isSearching ?? this.isSearching,
      result: result ?? this.result,
      provinces: provinces ?? this.provinces,
      trips: trips ?? this.trips,
    );
  }

  @override
  List<Object?> get props => [isSearching, result, provinces, trips];
}
