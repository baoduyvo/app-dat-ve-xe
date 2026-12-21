import 'package:intl/intl.dart';

extension FormatNumberMoneyExtension on num {
  String get formatVND {
    final formatter = NumberFormat.currency(locale: 'vi_VN', symbol: '₫');
    return formatter.format(this);
  }
}
