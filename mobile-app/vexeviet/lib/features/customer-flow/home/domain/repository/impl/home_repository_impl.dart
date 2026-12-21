// home_repository_impl.dart
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/popular_trip_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/repository/home_repository.dart';

@Injectable(as: HomeRepository)
class HomeRepositoryImpl implements HomeRepository {
  final BaseApiClient baseApiClient;

  HomeRepositoryImpl({required this.baseApiClient});

  @override
  Future<List<PopularTripResponse>> getPopularRoutes({int limit = 5}) async {
    try {
      final response = await baseApiClient.get(
        '${AppEndpoint.homePopularRoutes}?limit=$limit',
      );

      LoggerHelper.info('getPopularRoutes response: ${response.data}');
      final List<dynamic> dataList = response.data['data'];

      return dataList
          .map((json) => PopularTripResponse.fromJson(json))
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to getPopularRoutes: $e');
      throw Exception(e);
    }
  }

  @override
  Future<List<PopularTripResponse>> getFeaturedRoutes({int limit = 5}) async {
    try {
      final response = await baseApiClient.get(
        '${AppEndpoint.homeFeaturedRoutes}?limit=$limit',
      );

      LoggerHelper.info('getFeaturedRoutes response: ${response.data}');
      final List<dynamic> dataList = response.data['data'];

      return dataList
          .map((json) => PopularTripResponse.fromJson(json))
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to getFeaturedRoutes: $e');
      throw Exception(e);
    }
  }
}