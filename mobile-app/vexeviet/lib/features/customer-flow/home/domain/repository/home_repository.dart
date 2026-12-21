import 'package:vexeviet/features/customer-flow/home/domain/model/response/popular_trip_response.dart';

abstract class HomeRepository {
  
  Future<List<PopularTripResponse>> getPopularRoutes({int limit = 5});

  Future<List<PopularTripResponse>> getFeaturedRoutes({int limit = 5});
}
