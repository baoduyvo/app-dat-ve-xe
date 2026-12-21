class OperatorInfo {
  final String? uuid;
  final int? id;
  final String? name;
  final String? slug;
  final String? email;
  final String? phone;
  final String? address;
  final String? city;
  final String? state;
  final String? country;
  final String? postalCode;
  final String? logoUrl;
  final String? description;
  final bool? isActive;

  const OperatorInfo({
    this.uuid,
    this.id,
    this.name,
    this.slug,
    this.email,
    this.phone,
    this.address,
    this.city,
    this.state,
    this.country,
    this.postalCode,
    this.logoUrl,
    this.description,
    this.isActive,
  });

  factory OperatorInfo.fromJson(Map<String, dynamic> json) {
    return OperatorInfo(
      uuid: json['uuid']?.toString(),
      id: (json['id'] as num?)?.toInt(),
      name: json['name']?.toString(),
      slug: json['slug']?.toString(),
      email: json['email']?.toString(),
      phone: json['phone']?.toString(),
      address: json['address']?.toString(),
      city: json['city']?.toString(),
      state: json['state']?.toString(),
      country: json['country']?.toString(),
      postalCode: json['postalCode']?.toString(),
      logoUrl: json['logoUrl']?.toString(),
      description: json['description']?.toString(),
      isActive: json['isActive'] as bool?,
    );
  }
}
