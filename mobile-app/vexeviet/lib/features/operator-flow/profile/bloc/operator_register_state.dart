import 'package:equatable/equatable.dart';
import '../../models/operator_info.dart';

enum OperatorRegisterStatus { initial, loading, success, failure }

class OperatorRegisterState extends Equatable {
  final OperatorRegisterStatus status;
  final OperatorInfo? operatorInfo;
  final String? error;

  const OperatorRegisterState({
    this.status = OperatorRegisterStatus.initial,
    this.operatorInfo,
    this.error,
  });

  OperatorRegisterState copyWith({
    OperatorRegisterStatus? status,
    OperatorInfo? operatorInfo,
    String? error,
  }) {
    return OperatorRegisterState(
      status: status ?? this.status,
      operatorInfo: operatorInfo ?? this.operatorInfo,
      error: error,
    );
  }

  @override
  List<Object?> get props => [status, operatorInfo, error];
}
