import 'package:flutter/material.dart';
import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/services/local_storage_service.dart';

part 'language_event.dart';
part 'language_state.dart';

@injectable
class LanguageBloc extends Bloc<LanguageEvent, LanguageState> {
  LanguageBloc() : super(const LanguageState()) {
    on<InitialLanguageEvent>(onInitialLanguage);
    on<ChangeLanguageEvent>(onChangeLanguage);
  }

  void onInitialLanguage(InitialLanguageEvent event, Emitter<LanguageState> emit) {
    final currentLanguage = LocalStorageService.getString('language_code');
    if (currentLanguage.isEmpty) {
      final languageDevice = WidgetsBinding.instance.platformDispatcher.locale;
      emit(state.copyWith(languageCode: languageDevice.languageCode));
    } else {
      emit(state.copyWith(languageCode: currentLanguage));
    }
  }

  Future<void> onChangeLanguage(ChangeLanguageEvent event, Emitter<LanguageState> emit) async {
    await LocalStorageService.setString('language_code', event.languageCode);
    emit(state.copyWith(languageCode: event.languageCode));
  }
}
