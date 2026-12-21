import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

class AppDropdown<T> extends StatelessWidget {
  final String label;
  final T? value;
  final List<T> items;
  final String? Function(T?)? validator;
  final void Function(T?)? onChanged;
  final String? hint;

  const AppDropdown({
    super.key,
    required this.label,
    required this.items,
    this.value,
    this.validator,
    this.onChanged,
    this.hint,
  });

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        // ---- Label ----
        Text(
          label,
          style: context.textStyle14.copyWith(
            fontWeight: FontWeight.w600,
            color: colorScheme.onSurface.withValues(alpha: 0.9),
          ),
        ),
        const SizedBox(height: 8),

        // ---- Dropdown Form Field ----
        DropdownButtonFormField<T>(
          initialValue: value,
          validator: validator,
          onChanged: onChanged,
          decoration: InputDecoration(
            filled: true,
            fillColor: colorScheme.surface,
            contentPadding:
                const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
            border: OutlineInputBorder(
              borderRadius: BorderRadius.circular(14),
              borderSide: BorderSide(
                color: colorScheme.outline.withOpacity(0.4),
              ),
            ),
            enabledBorder: OutlineInputBorder(
              borderRadius: BorderRadius.circular(14),
              borderSide: BorderSide(
                color: colorScheme.outline.withOpacity(0.3),
              ),
            ),
            focusedBorder: OutlineInputBorder(
              borderRadius: BorderRadius.circular(14),
              borderSide: BorderSide(
                color: colorScheme.primary,
                width: 1.4,
              ),
            ),
          ),
          icon: Icon(
            Icons.arrow_drop_down_rounded,
            color: colorScheme.onSurface.withValues(alpha: 0.7),
            size: 26,
          ),
          hint: Text(
            hint ?? "",
            style: context.textStyle14.copyWith(
              color: colorScheme.onSurface.withValues(alpha: 0.5),
            ),
          ),
          items: items
              .map(
                (item) => DropdownMenuItem<T>(
                  value: item,
                  child: Text(
                    item.toString(),
                    style: context.textStyle14.copyWith(
                      color: colorScheme.onSurface,
                    ),
                  ),
                ),
              )
              .toList(),
        ),
      ],
    );
  }
}
