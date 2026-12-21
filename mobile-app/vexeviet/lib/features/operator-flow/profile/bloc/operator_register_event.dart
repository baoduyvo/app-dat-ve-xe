import 'dart:io';
import 'package:equatable/equatable.dart';
import '../../models/request/operator_register_request.dart';

abstract class OperatorRegisterEvent extends Equatable {
  const OperatorRegisterEvent();

  @override
  List<Object?> get props => [];
}

class OperatorRegisterSubmitted extends OperatorRegisterEvent {
  final OperatorRegisterRequest request;
  final File file;

  const OperatorRegisterSubmitted({
    required this.request,
    required this.file,
  });

  @override
  List<Object?> get props => [request, file];
}
