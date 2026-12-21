import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';

part 'app_setting_event.dart';
part 'app_setting_state.dart';

@LazySingleton()
class AppSettingBloc extends Bloc<AppSettingEvent, AppSettingState> {
  AppSettingBloc() : super(AppSettingInitial()) {
    on<AppSettingEvent>((event, emit) {
      // TODO: implement event handler
    });
  }
}
