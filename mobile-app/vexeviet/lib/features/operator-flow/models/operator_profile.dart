class OperatorProfile {
  final String? uuid;
  final String? email;
  final String? role;
  final String? userName;
  final String? fullName;
  final String? avatarUrl;
  final String? phoneNumber;
  final bool? isActive;

  const OperatorProfile({
    this.uuid,
    this.email,
    this.role,
    this.userName,
    this.fullName,
    this.avatarUrl,
    this.phoneNumber,
    this.isActive,
  });

  factory OperatorProfile.fromJson(Map<String, dynamic> json) {
    return OperatorProfile(
      uuid: json['uuid']?.toString() ?? json['uid']?.toString(),
      email: json['email']?.toString(),
      role: json['role']?.toString(),
      userName: json['userName']?.toString(),
      fullName: json['fullName']?.toString(),
      avatarUrl: json['avatarUrl']?.toString(),
      phoneNumber: json['phoneNumber']?.toString(),
      isActive: json['isActive'] as bool?,
    );
  }
}
