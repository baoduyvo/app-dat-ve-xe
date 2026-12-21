import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:url_launcher/url_launcher.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/format_number_money_ext.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/booking_create_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/pickup_dropoff_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_search_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/validate_promotion_response.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/trip/payment_method_bottom_sheet.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/trip/promotions_bottom_sheet.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/enum/payment_method.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/request/payment_create_url_request.dart';

class BookingConfirmScreen extends StatefulWidget {
  final TripSearchResponse trip;
  final List<String> selectedSeats;
  final double totalPrice;
  final PickupDropoffResponse pickup;
  final PickupDropoffResponse dropoff;

  const BookingConfirmScreen({
    super.key,
    required this.trip,
    required this.selectedSeats,
    required this.totalPrice,
    required this.pickup,
    required this.dropoff,
  });

  @override
  State<BookingConfirmScreen> createState() => _BookingConfirmScreenState();
}

class _BookingConfirmScreenState extends State<BookingConfirmScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameController = TextEditingController();
  final _phoneController = TextEditingController();
  final _emailController = TextEditingController();
  final _promoCodeController = TextEditingController();

  PaymentMethod? _selectedPaymentMethod;

  ValidatePromotionResponse? _validatedPromotion;
  bool _isValidatingPromo = false;

  @override
  void dispose() {
    _nameController.dispose();
    _phoneController.dispose();
    _emailController.dispose();
    _promoCodeController.dispose();
    super.dispose();
  }

  void _showPaymentMethodBottomSheet() {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) => PaymentMethodBottomSheet(
        selectedMethod: _selectedPaymentMethod,
        onMethodSelected: (method) {
          setState(() {
            _selectedPaymentMethod = method;
          });
        },
      ),
    );
  }

  double get _finalTotal {
    if (_validatedPromotion != null && _validatedPromotion!.valid) {
      return _validatedPromotion!.finalAmount ?? widget.totalPrice;
    }
    return widget.totalPrice;
  }

  double get _discountAmount {
    if (_validatedPromotion != null && _validatedPromotion!.valid) {
      return _validatedPromotion!.discountAmount ?? 0;
    }
    return 0;
  }

  // show promotions bottom sheet
  void _showPromotionsBottomSheet() {
    context.read<BookingTicketBloc>().add(GetActivePromotionsEvent());

    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (__) => BlocProvider.value(
        value: context.read<BookingTicketBloc>(),
        child: PromotionsBottomSheet(
          onPromotionSelected: (promo) {
            _promoCodeController.text = promo.code;
          },
        ),
      ),
    );
  }

  // Validate promotion
  void _validatePromoCode() {
    final code = _promoCodeController.text.trim();
    if (code.isEmpty) {
      ToastHelper.showErrorToast(context, 'Vui lòng nhập mã giảm giá');
      return;
    }

    setState(() => _isValidatingPromo = true);

    context.read<BookingTicketBloc>().add(
      ValidatePromotionEvent(
        code: code,
        tripId: widget.trip.tripId,
        subtotal: widget.totalPrice,
      ),
    );
  }

  void _listenValidatePromotionStatus(BookingTicketState state) {
    setState(() => _isValidatingPromo = false);

    if (state.validatePromotionStatus == ValidatePromotionStatus.failure) {
      setState(() => _validatedPromotion = null);
      ToastHelper.showErrorToast(context, state.errorMessage);
      return;
    }

    if (state.validatePromotionStatus == ValidatePromotionStatus.success) {
      if (state.validatedPromotion.valid) {
        setState(() => _validatedPromotion = state.validatedPromotion);
        ToastHelper.showSuccessToast(
          context,
          'Áp dụng mã giảm giá thành công!',
        );
      } else {
        setState(() => _validatedPromotion = null);
        ToastHelper.showErrorToast(context, state.validatedPromotion.message);
      }
    }
  }

  // Confirm booking
  void _onConfirmBooking() {
    if (!_formKey.currentState!.validate()) return;

    if (_selectedPaymentMethod == null) {
      ToastHelper.showErrorToast(
        context,
        'Vui lòng chọn phương thức thanh toán',
      );
      return;
    }

    final bookingRequest = BookingCreateRequest(
      tripId: widget.trip.tripId,
      seatNumbers: widget.selectedSeats,
      pickupPointId: widget.pickup.id,
      dropoffPointId: widget.dropoff.id,
      passengerName: _nameController.text,
      passengerPhone: _phoneController.text,
      passengerEmail: _emailController.text,
      promotionCode: _validatedPromotion?.code,
    );
    context.read<BookingTicketBloc>().add(CreateBookingEvent(bookingRequest));
  }

  void _listenCreateBookingStatus(BookingTicketState state) {
    if (state.createBookingStatus == CreateBookingStatus.failure) {
      ToastHelper.showErrorToast(
        context,
        'Lỗi khi tạo booking: ${state.errorMessage}',
      );
      return;
    }

    if (state.createBookingStatus == CreateBookingStatus.success) {
      final request = PaymentCreateUrlRequest(
        amount: _finalTotal,
        bookingInfo: state.booking.bookingCode,
        bookingId: state.booking.bookingId,
        paymentMethod: _selectedPaymentMethod!,
      );
      context.read<BookingTicketBloc>().add(CreatePaymentUrlEvent(request));
    }
  }

  void _listenCreatePaymentUrlStatus(BookingTicketState state) {
    if (state.createPaymentUrlStatus == CreatePaymentUrlStatus.failure) {
      ToastHelper.showErrorToast(
        context,
        'Lỗi khi tạo payment url: ${state.errorMessage}',
      );
      return;
    }

    if (state.createPaymentUrlStatus == CreatePaymentUrlStatus.success) {
      _openRedirectPaymentUrl(state.paymentUrl.url);
    }
  }

  void _openRedirectPaymentUrl(String? url) async {
    if (url == null || url.isEmpty) {
      ToastHelper.showErrorToast(context, 'Lỗi khi mở link thanh toán');
      return;
    }
    final uri = Uri.parse(url);
    final canLaunch = await canLaunchUrl(uri);
    if (canLaunch) {
      await launchUrl(uri, mode: LaunchMode.externalApplication);
    } else {
      if (!mounted) return;
      ToastHelper.showErrorToast(context, 'Lỗi khi mở link thanh toán');
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final trip = widget.trip;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          "Xác nhận đặt vé",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        backgroundColor: colorScheme.surface,
        centerTitle: true,
        elevation: 0,
      ),
      body: MultiBlocListener(
        listeners: [
          BlocListener<BookingTicketBloc, BookingTicketState>(
            listenWhen: (prev, curr) {
              return prev.validatePromotionStatus !=
                  curr.validatePromotionStatus;
            },
            listener: (__, state) {
              _listenValidatePromotionStatus(state);
            },
          ),
          BlocListener<BookingTicketBloc, BookingTicketState>(
            listenWhen: (prev, curr) {
              return prev.createPaymentUrlStatus != curr.createPaymentUrlStatus;
            },
            listener: (__, state) {
              _listenCreatePaymentUrlStatus(state);
            },
          ),
        ],
        child: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 24),
            child: Form(
              key: _formKey,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Trip Summary
                  Container(
                    padding: const EdgeInsets.all(16),
                    decoration: BoxDecoration(
                      color: Colors.white,
                      borderRadius: BorderRadius.circular(16),
                      boxShadow: [
                        BoxShadow(
                          color: Colors.black.withValues(alpha: 0.05),
                          blurRadius: 10,
                          offset: const Offset(0, 4),
                        ),
                      ],
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          trip.operatorsName ?? 'Nhà xe',
                          style: context.textStyle18.copyWith(
                            fontWeight: FontWeight.w700,
                            color: colorScheme.primary,
                          ),
                        ),
                        const SizedBox(height: 8),
                        Row(
                          children: [
                            Icon(
                              Icons.directions_bus_rounded,
                              color: colorScheme.primary,
                              size: 24,
                            ),
                            const SizedBox(width: 8),
                            Expanded(
                              child: Text(
                                "${trip.from} → ${trip.to}",
                                style: context.textStyle16.copyWith(
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 8),
                        Row(
                          spacing: 16,
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Text(
                              "Khởi hành: ${trip.departureTime} (${trip.duration})",
                              style: context.textStyle14.copyWith(
                                color: Colors.grey[700],
                              ),
                            ),
                            Expanded(
                              child: Text(
                                "Loại: ${trip.vehicleType}",
                                style: context.textStyle14.copyWith(
                                  color: Colors.grey[700],
                                ),
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                              ),
                            ),
                          ],
                        ),

                        const Divider(height: 24, color: AppColor.gray500),

                        Text(
                          "Ghế đã chọn: ${widget.selectedSeats.join(', ')}",
                          style: context.textStyle14.copyWith(
                            color: Colors.grey[800],
                          ),
                        ),

                        const Divider(height: 24, color: AppColor.gray500),

                        _buildLocationRow(
                          icon: Icons.location_on_outlined,
                          title: "Điểm đón",
                          value: widget.pickup.name,
                        ),

                        const SizedBox(height: 8),

                        _buildLocationRow(
                          icon: Icons.flag_outlined,
                          title: "Điểm trả",
                          value: widget.dropoff.name,
                        ),
                      ],
                    ),
                  ),

                  const SizedBox(height: 32),

                  // Passenger Info
                  Text(
                    "Thông tin hành khách",
                    style: context.textStyle18.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: "Họ và tên",
                    hintText: "Nguyễn Văn A",
                    controller: _nameController,
                    validator: (v) =>
                        v == null || v.isEmpty ? "Vui lòng nhập họ tên" : null,
                    prefixIcon: Icons.person_outline,
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: "Số điện thoại",
                    hintText: "0987654321",
                    controller: _phoneController,
                    keyboardType: TextInputType.phone,
                    validator: (v) => v == null || v.length < 9
                        ? "Số điện thoại không hợp lệ"
                        : null,
                    prefixIcon: Icons.phone_outlined,
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: "Email",
                    hintText: "example@gmail.com",
                    controller: _emailController,
                    keyboardType: TextInputType.emailAddress,
                    validator: (v) => v == null || !v.contains("@")
                        ? "Email không hợp lệ"
                        : null,
                    prefixIcon: Icons.email_outlined,
                  ),

                  const SizedBox(height: 32),

                  // Promotion Code Section
                  Text(
                    "Mã giảm giá",
                    style: context.textStyle18.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 16),

                  AppCard(
                    child: Column(
                      children: [
                        Row(
                          spacing: 12,
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          crossAxisAlignment: CrossAxisAlignment.end,
                          children: [
                            Expanded(
                              flex: 2,
                              child: AppTextField(
                                label: "Nhập mã giảm giá",
                                hintText: "VD: SUMMER2026",
                                controller: _promoCodeController,
                                prefixIcon: Icons.discount_outlined,
                                textCapitalization:
                                    TextCapitalization.characters,
                              ),
                            ),
                            Expanded(
                              flex: 1,
                              child: AppButton(
                                label: "Áp dụng",
                                isLoading: _isValidatingPromo,
                                onPressed: _validatePromoCode,
                                type: AppButtonType.secondary,
                                padding: EdgeInsets.zero,
                              ),
                            ),
                          ],
                        ),

                        const SizedBox(height: 12),

                        // Show available promotions button
                        InkWell(
                          onTap: _showPromotionsBottomSheet,
                          child: Row(
                            children: [
                              Icon(
                                Icons.local_offer_outlined,
                                size: 16,
                                color: colorScheme.primary,
                              ),
                              const SizedBox(width: 8),
                              Text(
                                "Xem mã giảm giá khả dụng",
                                style: context.textStyle14.copyWith(
                                  color: colorScheme.primary,
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ],
                    ),
                  ),

                  // Show applied promotion
                  if (_validatedPromotion != null && _validatedPromotion!.valid)
                    Container(
                      margin: const EdgeInsets.only(top: 16),
                      padding: const EdgeInsets.all(12),
                      decoration: BoxDecoration(
                        color: Colors.green.withValues(alpha: 0.1),
                        borderRadius: BorderRadius.circular(12),
                        border: Border.all(color: Colors.green),
                      ),
                      child: Row(
                        children: [
                          Icon(Icons.check_circle, color: Colors.green[700]),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  _validatedPromotion!.code ?? '',
                                  style: context.textStyle14.copyWith(
                                    fontWeight: FontWeight.w600,
                                    color: Colors.green[700],
                                  ),
                                ),
                                Text(
                                  _validatedPromotion!.description ?? '',
                                  style: context.textStyle12.copyWith(
                                    color: Colors.green[600],
                                  ),
                                ),
                                Text(
                                  "Bạn đã tiết kiệm được ${_validatedPromotion!.discountAmount?.formatVND}",
                                  style: context.textStyle12.copyWith(
                                    color: Colors.green[600],
                                  ),
                                ),
                              ],
                            ),
                          ),
                          IconButton(
                            icon: const Icon(Icons.close, size: 20),
                            color: Colors.green[700],
                            onPressed: () {
                              setState(() {
                                _validatedPromotion = null;
                                _promoCodeController.clear();
                              });
                            },
                          ),
                        ],
                      ),
                    ),

                  const SizedBox(height: 32),

                  // Payment Method Selection
                  Text(
                    "Phương thức thanh toán",
                    style: context.textStyle18.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 16),
                  InkWell(
                    onTap: _showPaymentMethodBottomSheet,
                    borderRadius: BorderRadius.circular(12),
                    child: Container(
                      padding: const EdgeInsets.all(16),
                      decoration: BoxDecoration(
                        color: Colors.white,
                        borderRadius: BorderRadius.circular(12),
                        border: Border.all(
                          color: _selectedPaymentMethod != null
                              ? colorScheme.primary
                              : Colors.grey.withValues(alpha: 0.3),
                        ),
                      ),
                      child: Row(
                        children: [
                          Icon(
                            Icons.payment,
                            color: _selectedPaymentMethod != null
                                ? colorScheme.primary
                                : Colors.grey[400],
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Text(
                              _selectedPaymentMethod?.label ??
                                  'Chọn phương thức thanh toán',
                              style: context.textStyle14.copyWith(
                                color: _selectedPaymentMethod != null
                                    ? Colors.grey[800]
                                    : Colors.grey[500],
                                fontWeight: _selectedPaymentMethod != null
                                    ? FontWeight.w600
                                    : FontWeight.w400,
                              ),
                            ),
                          ),
                          Icon(
                            Icons.arrow_forward_ios,
                            size: 16,
                            color: Colors.grey[400],
                          ),
                        ],
                      ),
                    ),
                  ),

                  const SizedBox(height: 32),

                  // Price Summary
                  Container(
                    padding: const EdgeInsets.all(16),
                    decoration: BoxDecoration(
                      color: Colors.white,
                      borderRadius: BorderRadius.circular(14),
                      boxShadow: [
                        BoxShadow(
                          color: Colors.black.withValues(alpha: 0.05),
                          blurRadius: 10,
                          offset: const Offset(0, 4),
                        ),
                      ],
                    ),
                    child: Column(
                      children: [
                        _buildPriceRow(
                          "Tạm tính",
                          widget.totalPrice.formatVND,
                          isTotal: false,
                        ),
                        if (_discountAmount > 0) ...[
                          const SizedBox(height: 8),
                          _buildPriceRow(
                            "Giảm giá",
                            "- ${_discountAmount.formatVND}",
                            isDiscount: true,
                          ),
                          const Divider(height: 24),
                        ],
                        _buildPriceRow(
                          "Tổng cộng",
                          _finalTotal.formatVND,
                          isTotal: true,
                        ),
                      ],
                    ),
                  ),

                  const SizedBox(height: 24),

                  BlocConsumer<BookingTicketBloc, BookingTicketState>(
                    listenWhen: (prev, curr) {
                      return prev.createBookingStatus !=
                          curr.createBookingStatus;
                    },
                    listener: (__, state) {
                      _listenCreateBookingStatus(state);
                    },
                    builder: (__, state) {
                      final isLoading =
                          state.createBookingStatus ==
                              CreateBookingStatus.loading ||
                          state.createPaymentUrlStatus ==
                              CreatePaymentUrlStatus.loading;

                      return AppButton(
                        label: "Xác nhận đặt vé",
                        isLoading: isLoading,
                        onPressed: _onConfirmBooking,
                        type: AppButtonType.primary,
                      );
                    },
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildLocationRow({
    required IconData icon,
    required String title,
    required String value,
  }) {
    final colorScheme = Theme.of(context).colorScheme;

    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Icon(icon, size: 18, color: colorScheme.primary),
        const SizedBox(width: 8),
        Text(
          "$title: ",
          style: context.textStyle14.copyWith(fontWeight: FontWeight.w600),
        ),
        Expanded(
          child: Text(
            value,
            style: context.textStyle14.copyWith(color: Colors.grey[800]),
          ),
        ),
      ],
    );
  }

  Widget _buildPriceRow(
    String label,
    String value, {
    bool isTotal = false,
    bool isDiscount = false,
  }) {
    final colorScheme = Theme.of(context).colorScheme;

    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text(
          label,
          style: context.textStyle16.copyWith(
            fontWeight: isTotal ? FontWeight.w600 : FontWeight.w400,
          ),
        ),
        Text(
          value,
          style: context.textStyle18.copyWith(
            color: isDiscount
                ? Colors.green[700]
                : isTotal
                ? colorScheme.primary
                : Colors.grey[800],
            fontWeight: isTotal ? FontWeight.w700 : FontWeight.w600,
          ),
        ),
      ],
    );
  }
}
