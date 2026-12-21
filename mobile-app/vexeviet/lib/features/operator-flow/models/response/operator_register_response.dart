import '../operator_info.dart';

class OperatorRegisterResponse {
  final OperatorInfo? operatorInfo;

  const OperatorRegisterResponse({this.operatorInfo});

  factory OperatorRegisterResponse.fromJson(Map<String, dynamic> json) {
    final operatorJson = (json['operator'] is Map<String, dynamic>)
        ? json['operator'] as Map<String, dynamic>
        : null;

    return OperatorRegisterResponse(
      operatorInfo: operatorJson == null ? null : OperatorInfo.fromJson(operatorJson),
    );
  }
}
