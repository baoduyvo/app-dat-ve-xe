import 'package:json_annotation/json_annotation.dart';

enum UserRole {
  @JsonValue('CLIENT')
  client,
  @JsonValue('OPERATOR')
  operator,
  @JsonValue('ADMIN')
  admin,
}

extension UserRoleExt on UserRole {
  String label() {
    switch (this) {
      case UserRole.client:
        return "Client";
      case UserRole.operator:
        return "Operator";
      case UserRole.admin:
        return "Admin";
    }
  }
}
