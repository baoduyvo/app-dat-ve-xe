import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/popular_trip_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/repository/home_repository.dart';

part 'home_client_event.dart';
part 'home_client_state.dart';

@injectable
class HomeClientBloc extends Bloc<HomeClientEvent, HomeClientState> {
  final HomeRepository homeRepository;

  HomeClientBloc({required this.homeRepository}) : super(const HomeClientState()) {
    on<GetPopularRoutesEvent>(_onGetPopularRoutes);
  }

  Future<void> _onGetPopularRoutes(
    GetPopularRoutesEvent event,
    Emitter<HomeClientState> emit,
  ) async {
    emit(state.copyWith(popularRoutesStatus: PopularRoutesStatus.loading));

    try {
      final routes = await homeRepository.getPopularRoutes(limit: event.limit);

      emit(state.copyWith(
        popularRoutesStatus: PopularRoutesStatus.success,
        popularRoutes: routes,
      ));
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onGetPopularRoutes: $e');
      emit(state.copyWith(
        popularRoutesStatus: PopularRoutesStatus.failure,
        errorMessage: e.toString(),
      ));
    }
  }
}