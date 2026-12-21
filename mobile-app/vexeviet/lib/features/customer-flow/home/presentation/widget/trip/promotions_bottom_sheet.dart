import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/extensions/format_number_money_ext.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/promotion_response.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/status/promotions_bottom_sheet_loading.dart';

class PromotionsBottomSheet extends StatelessWidget {
  final Function(PromotionResponse) onPromotionSelected;

  const PromotionsBottomSheet({super.key, required this.onPromotionSelected});

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      height: MediaQuery.of(context).size.height * 0.7,
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 24),
      decoration: const BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Header
          Row(
            children: [
              Text(
                "Mã giảm giá khả dụng",
                style: context.textStyle18.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const Spacer(),
              IconButton(
                onPressed: () => Navigator.pop(context),
                icon: const Icon(Icons.close),
              ),
            ],
          ),
          const SizedBox(height: 16),

          // Promotions list
          Expanded(
            child: BlocBuilder<BookingTicketBloc, BookingTicketState>(
              builder: (__, state) {
                if (state.activePromotionsStatus ==
                    ActivePromotionsStatus.loading) {
                  return const PromotionsBottomSheetLoading();
                }

                if (state.activePromotions.isEmpty) {
                  return Center(
                    child: Text(
                      "Không có mã giảm giá nào",
                      style: context.textStyle14.copyWith(
                        color: Colors.grey[600],
                      ),
                    ),
                  );
                }

                return ListView.builder(
                  itemCount: state.activePromotions.length,
                  itemBuilder: (_, index) {
                    final promo = state.activePromotions[index];
                    return _buildPromotionCard(context, promo, colorScheme);
                  },
                );
              },
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildPromotionCard(
    BuildContext context,
    PromotionResponse promo,
    ColorScheme scheme,
  ) {
    return GestureDetector(
      onTap: () {
        onPromotionSelected(promo);
        Navigator.pop(context);
      },
      child: Container(
        margin: const EdgeInsets.only(bottom: 12),
        padding: const EdgeInsets.all(16),
        decoration: BoxDecoration(
          color: scheme.primary.withValues(alpha: 0.05),
          borderRadius: BorderRadius.circular(12),
          border: Border.all(color: scheme.primary.withValues(alpha: 0.3)),
        ),
        child: Row(
          children: [
            // Icon
            Container(
              width: 48,
              height: 48,
              decoration: BoxDecoration(
                color: scheme.primary,
                borderRadius: BorderRadius.circular(8),
              ),
              child: const Icon(Icons.discount, color: Colors.white),
            ),
            const SizedBox(width: 16),

            // Info
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    promo.code,
                    style: context.textStyle16.copyWith(
                      fontWeight: FontWeight.w700,
                      color: scheme.primary,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    promo.description,
                    style: context.textStyle12.copyWith(
                      color: Colors.grey[700],
                    ),
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                  ),
                  if (promo.maxDiscountAmount != null &&
                      promo.maxDiscountAmount! > 0) ...[
                    const SizedBox(height: 4),
                    Text(
                      "Tối đa: ${promo.maxDiscountAmount!.formatVND}",
                      style: context.textStyle12.copyWith(
                        color: Colors.grey[700],
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ],
                ],
              ),
            ),

            // Discount badge
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
              decoration: BoxDecoration(
                color: scheme.primary,
                borderRadius: BorderRadius.circular(20),
              ),
              child: Text(
                promo.displayDiscount,
                style: context.textStyle14.copyWith(
                  color: Colors.white,
                  fontWeight: FontWeight.w700,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
