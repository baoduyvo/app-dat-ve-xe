part of 'home_client_bloc.dart';

enum PopularRoutesStatus { initial, loading, success, failure }

class HomeClientState extends Equatable {
  final PopularRoutesStatus popularRoutesStatus;
  final List<PopularTripResponse> popularRoutes;
  final String errorMessage;

  const HomeClientState({
    this.popularRoutesStatus = PopularRoutesStatus.initial,
    this.popularRoutes = const [],
    this.errorMessage = '',
  });

  HomeClientState copyWith({
    PopularRoutesStatus? popularRoutesStatus,
    List<PopularTripResponse>? popularRoutes,
    String? errorMessage,
  }) {
    return HomeClientState(
      popularRoutesStatus: popularRoutesStatus ?? this.popularRoutesStatus,
      popularRoutes: popularRoutes ?? this.popularRoutes,
      errorMessage: errorMessage ?? this.errorMessage,
    );
  }

  @override
  List<Object?> get props => [popularRoutesStatus, popularRoutes, errorMessage];
}
