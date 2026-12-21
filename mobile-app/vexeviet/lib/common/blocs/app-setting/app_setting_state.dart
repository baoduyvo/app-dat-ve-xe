part of 'app_setting_bloc.dart';

sealed class AppSettingState extends Equatable {
  const AppSettingState();
  
  @override
  List<Object> get props => [];
}

final class AppSettingInitial extends AppSettingState {}
