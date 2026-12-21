part of 'language_bloc.dart';

class LanguageState extends Equatable {
  final String languageCode;
  final String languageCountry;

  const LanguageState({
    this.languageCode = 'vi',
    this.languageCountry = 'VN',
  });

  LanguageState copyWith({String? languageCode, String? languageCountry}) {
    return LanguageState(
      languageCode: languageCode ?? this.languageCode,
      languageCountry: languageCountry ?? this.languageCountry,
    );
  }

  @override
  List<Object?> get props => [languageCode, languageCountry];
}
