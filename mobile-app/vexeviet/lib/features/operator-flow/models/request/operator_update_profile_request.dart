class OperatorUpdateProfileRequest {
  final String? fullName;
  final String? phoneNumber;

  const OperatorUpdateProfileRequest({
    this.fullName,
    this.phoneNumber,
  });

  Map<String, dynamic> toJson() {
    final Map<String, dynamic> data = {};

    final name = fullName?.trim();
    if (name != null && name.isNotEmpty) {
      data['fullName'] = name;
    }

    final phone = phoneNumber?.trim();
    if (phone != null && phone.isNotEmpty) {
      data['phoneNumber'] = phone;
    }

    return data;
  }
}
