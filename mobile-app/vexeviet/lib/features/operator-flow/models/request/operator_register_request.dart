class OperatorRegisterRequest {
  final String name;
  final String slug;
  final String businessLicense;
  final String taxCode;
  final String address;
  final String city;
  final String state;
  final String country;
  final String postalCode;
  final String phone;
  final String email;
  final String description;

  const OperatorRegisterRequest({
    required this.name,
    required this.slug,
    required this.businessLicense,
    required this.taxCode,
    required this.address,
    required this.city,
    required this.state,
    required this.country,
    required this.postalCode,
    required this.phone,
    required this.email,
    required this.description,
  });

  Map<String, dynamic> toQueryParameters() => {
    'name': name,
    'slug': slug,
    'businessLicense': businessLicense,
    'taxCode': taxCode,
    'address': address,
    'city': city,
    'state': state,
    'country': country,
    'postalCode': postalCode,
    'phone': phone,
    'email': email,
    'description': description,
  };
}
