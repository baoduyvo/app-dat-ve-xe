import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/search_location_type.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/search_location_response.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';

class LocationSearchInput extends StatefulWidget {
  final String label;
  final String hint;
  final TextEditingController controller;
  final SearchLocationType searchType;

  const LocationSearchInput({
    super.key,
    required this.label,
    required this.hint,
    required this.controller,
    required this.searchType,
  });

  @override
  State<LocationSearchInput> createState() => _LocationSearchInputState();
}

class _LocationSearchInputState extends State<LocationSearchInput> {
  final LayerLink _link = LayerLink();
  OverlayEntry? _overlay;

  Timer? _debounce;

  bool _shouldShowOverlay = false;
  bool _ignoreTextChange = false;

  @override
  void initState() {
    super.initState();
    widget.controller.addListener(_onChanged);
  }

  @override
  void dispose() {
    widget.controller.removeListener(_onChanged);
    _overlay?.remove();
    _debounce?.cancel();
    super.dispose();
  }

  void _onChanged() {
    if (_ignoreTextChange) return;

    final keyword = widget.controller.text.trim();

    _debounce?.cancel();

    if (keyword.isEmpty) {
      if (_shouldShowOverlay) {
        setState(() {
          _shouldShowOverlay = false;
        });
        _removeOverlay();
      }
      return;
    }

    _debounce = Timer(const Duration(milliseconds: 300), () {
      context.read<BookingTicketBloc>().add(
        SearchLocationEvent(keyword, widget.searchType),
      );

      if (!_shouldShowOverlay) {
        setState(() {
          _shouldShowOverlay = true;
        });
        WidgetsBinding.instance.addPostFrameCallback((_) {
          _showOverlay();
        });
      }
    });
  }

  void _showOverlay() {
    if (_overlay != null) return;

    final bookingBloc = context.read<BookingTicketBloc>();

    _overlay = OverlayEntry(
      builder: (context) => Stack(
        children: [
          Positioned.fill(
            child: GestureDetector(
              behavior: HitTestBehavior.translucent,
              onTap: _removeOverlay,
            ),
          ),

          // Popup
          Positioned(
            width: MediaQuery.of(context).size.width - 48,
            child: CompositedTransformFollower(
              link: _link,
              showWhenUnlinked: false,
              offset: const Offset(-10, 80),
              child: Material(
                color: Colors.transparent,
                child: BlocProvider.value(
                  value: bookingBloc,
                  child: _SuggestionPopup(onSelect: _onSelectPlace),
                ),
              ),
            ),
          ),
        ],
      ),
    );

    Overlay.of(context).insert(_overlay!);
  }

  void _removeOverlay() {
    _overlay?.remove();
    _overlay?.dispose();
    _overlay = null;

    if (_shouldShowOverlay) {
      setState(() {
        _shouldShowOverlay = false;
      });
    }
  }

  void _onSelectPlace(SearchLocationResponse location) {
    _ignoreTextChange = true; // Bật flag trước khi set text
    widget.controller.text = location.locationName;
    _ignoreTextChange = false; // Tắt flag sau khi set

    setState(() {
      _shouldShowOverlay = false;
    });

    _removeOverlay();
  }

  @override
  Widget build(BuildContext context) {
    return CompositedTransformTarget(
      link: _link,
      child: AppTextField(
        label: widget.label,
        hintText: widget.hint,
        controller: widget.controller,
      ),
    );
  }
}

class _SuggestionPopup extends StatelessWidget {
  final Function(SearchLocationResponse location) onSelect;

  const _SuggestionPopup({required this.onSelect});

  @override
  Widget build(BuildContext context) {
    return BlocBuilder<BookingTicketBloc, BookingTicketState>(
      buildWhen: (prev, curr) {
        return (prev.searchTrip.isSearching && !curr.searchTrip.isSearching) ||
            prev.searchTrip.provinces != curr.searchTrip.provinces;
      },
      builder: (context, state) {
        return AnimatedContainer(
          duration: const Duration(milliseconds: 200),
          curve: Curves.easeOut,
          height: 300,
          decoration: BoxDecoration(
            color: AppColor.white,
            borderRadius: BorderRadius.circular(14),
            boxShadow: [
              BoxShadow(
                blurRadius: 20,
                spreadRadius: 0,
                offset: const Offset(0, 4),
                color: Colors.black.withValues(alpha: 0.15),
              ),
            ],
          ),
          child: ClipRRect(
            borderRadius: BorderRadius.circular(14),
            child: _SuggestionLocationResult(onSelect: onSelect),
          ),
        );
      },
    );
  }
}

class _SuggestionLocationResult extends StatelessWidget {
  final Function(SearchLocationResponse location) onSelect;

  const _SuggestionLocationResult({required this.onSelect});

  @override
  Widget build(BuildContext context) {
    return BlocBuilder<BookingTicketBloc, BookingTicketState>(
      builder: (_, state) {
        if (state.isLoading) {
          return const SizedBox(
            height: 200,
            child: Center(child: CircularProgressIndicator()),
          );
        }

        final provinces = state.searchTrip.provinces;

        if (provinces.isEmpty) {
          return Center(
            child: Column(
              spacing: 8,
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Icon(
                  Icons.search_off_outlined,
                  color: AppColor.muted,
                  size: 48,
                ),
                Text(
                  'Không tìm thấy địa điểm nào.',
                  style: context.textStyle16,
                ),
              ],
            ),
          );
        }

        return ListView.separated(
          itemCount: provinces.length,
          padding: const EdgeInsets.symmetric(vertical: 16, horizontal: 16),
          separatorBuilder: (_, __) => const SizedBox(height: 12),
          itemBuilder: (_, idx) {
            final p = provinces[idx];
            return GestureDetector(
              behavior: HitTestBehavior.opaque,
              onTap: () => onSelect(p),
              child: Row(
                spacing: 8,
                children: [
                  const Icon(Icons.location_on_outlined),
                  Expanded(
                    child: Text(
                      p.locationName,
                      style: context.textStyle14,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                  ),
                ],
              ),
            );
          },
        );
      },
    );
  }
}
