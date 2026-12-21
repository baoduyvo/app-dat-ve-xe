part of 'payment_bloc.dart';

enum PaymentStateStatus { initial, loading, success, failed }

class PaymentState extends Equatable {
  final PaymentStateStatus status;
  final String errorMessage;
  final bool isLoading;

  final PaymentDetailResponse paymentDetail;

  const PaymentState({
    required this.status,
    this.errorMessage = '',
    this.isLoading = false,
    required this.paymentDetail,
  });

  factory PaymentState.initial() => PaymentState(
    status: PaymentStateStatus.initial,
    paymentDetail: PaymentDetailResponse.empty,
  );

  PaymentState copyWith({
    PaymentStateStatus? status,
    PaymentDetailResponse? paymentDetail,
    String? errorMessage,
    bool? isLoading,
  }) {
    return PaymentState(
      status: status ?? this.status,
      paymentDetail: paymentDetail ?? this.paymentDetail,
      errorMessage: errorMessage ?? this.errorMessage,
      isLoading: isLoading ?? this.isLoading,
    );
  }

  @override
  List<Object?> get props => [status, errorMessage, isLoading, paymentDetail];
}
