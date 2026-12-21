import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

enum StatusType { pending, confirmed, cancelled, completed }

class StatusBadge extends StatelessWidget {
  final StatusType status;
  final EdgeInsetsGeometry padding;

  const StatusBadge({
    super.key,
    required this.status,
    this.padding = const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
  });

  Color _backgroundColor() {
    switch (status) {
      case StatusType.pending:
        return Colors.amber.withValues(alpha: 0.15);
      case StatusType.confirmed:
        return Colors.green.withValues(alpha: 0.15);
      case StatusType.cancelled:
        return Colors.red.withValues(alpha: 0.15);
      case StatusType.completed:
        return Colors.blue.withValues(alpha: 0.15);
    }
  }

  Color _textColor() {
    switch (status) {
      case StatusType.pending:
        return Colors.amber.shade700;
      case StatusType.confirmed:
        return Colors.green.shade700;
      case StatusType.cancelled:
        return Colors.red.shade700;
      case StatusType.completed:
        return Colors.blue.shade700;
    }
  }

  String _label() {
    switch (status) {
      case StatusType.pending:
        return "Pending";
      case StatusType.confirmed:
        return "Confirmed";
      case StatusType.cancelled:
        return "Cancelled";
      case StatusType.completed:
        return "Completed";
    }
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: padding,
      decoration: BoxDecoration(
        color: _backgroundColor(),
        borderRadius: BorderRadius.circular(50),
      ),
      child: Text(
        _label(),
        style: context.textStyle12.copyWith(
          color: _textColor(),
          fontWeight: FontWeight.w600,
          letterSpacing: 0.2,
        ),
      ),
    );
  }
}
