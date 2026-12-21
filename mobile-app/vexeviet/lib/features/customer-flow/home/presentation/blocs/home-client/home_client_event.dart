part of 'home_client_bloc.dart';

sealed class HomeClientEvent extends Equatable {
  const HomeClientEvent();

  @override
  List<Object> get props => [];
}

class GetPopularRoutesEvent extends HomeClientEvent {
  final int limit;

  const GetPopularRoutesEvent({this.limit = 5});

  @override
  List<Object> get props => [limit];
}