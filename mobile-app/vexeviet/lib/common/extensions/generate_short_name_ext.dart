extension ShortNameExtension on String {
  String get toShortName {
    final words =
        trim().split(RegExp(r'\s+')).where((w) => w.isNotEmpty).toList();

    if (words.isEmpty) return '';

    if (words.length == 1) {
      final word = words[0];
      return word.length >= 2
          ? word.substring(0, 2).toUpperCase()
          : word.toUpperCase();
    } else {
      final firstLetter = words.first.isNotEmpty ? words.first[0] : '';
      final lastLetter = words.last.isNotEmpty ? words.last[0] : '';
      return (firstLetter + lastLetter).toUpperCase();
    }
  }
}
