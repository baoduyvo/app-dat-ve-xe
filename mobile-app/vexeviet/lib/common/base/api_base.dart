import 'package:dio/dio.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:vexeviet/common/di/injector.dart';
import 'package:vexeviet/common/repositories/auth_repository.dart';

class ApiBase {
  final Dio dio;
  final FlutterSecureStorage storage;

  ApiBase._internal(this.dio, this.storage);

  static final ApiBase _instance = ApiBase._create();

  factory ApiBase() => _instance;

  static ApiBase _create() {
    final storage = const FlutterSecureStorage();
    final dio = Dio(
      BaseOptions(
        connectTimeout: const Duration(seconds: 10),
        receiveTimeout: const Duration(seconds: 10),
      ),
    );

    dio.options.baseUrl = const String.fromEnvironment(
      'API_BASE_URL',
      defaultValue: 'https://api.example.com',
    );

    dio.options.connectTimeout = const Duration(seconds: 10);
    dio.options.receiveTimeout = const Duration(seconds: 10);

    final client = ApiBase._internal(dio, storage);

    dio.interceptors.add(
      InterceptorsWrapper(
        onRequest: (options, handler) async {
          final token = await storage.read(key: 'jwt_token');
          if (token != null) {
            options.headers['Authorization'] = 'Bearer $token';
          }
          handler.next(options);
        },
        onError: (error, handler) async {
          final authRepository = getIt<AuthRepository>();
          if (error.response?.statusCode == 401) {
            try {
              final newToken = await authRepository.refreshToken();
              if (newToken != null) {
                await storage.write(key: 'jwt_token', value: newToken);
                error.requestOptions.headers['Authorization'] =
                    'Bearer $newToken';
                final cloned = await dio.fetch(error.requestOptions);
                return handler.resolve(cloned);
              } else {
                await authRepository.logout();
              }
            } catch (_) {
              await authRepository.logout();
            }
          }
          handler.next(error);
        },
      ),
    );

    return client;
  }

  // Set interceptors
  ApiBase configInterceptor(Interceptor interceptor) {
    dio.interceptors.add(interceptor);
    return this;
  }

  // Set authentication token dynamically
  ApiBase setAuthToken(String token) {
    dio.options.headers["Authorization"] = "Bearer $token";
    return this;
  }

  // GET request
  Future<Response> get(
    String endpoint, {
    Map<String, dynamic>? params,
    dynamic data,
  }) async {
    try {
      return await dio.get(endpoint, queryParameters: params, data: data);
    } catch (e) {
      throw Exception(e);
    }
  }

  // POST request
  Future<Response> post(String endpoint, {dynamic data}) async {
    try {
      return await dio.post(endpoint, data: data);
    } catch (e) {
      throw Exception(e);
    }
  }

  // PUT request
  Future<Response> put(String endpoint, {dynamic data}) async {
    try {
      return await dio.put(endpoint, data: data);
    } catch (e) {
      throw Exception(e);
    }
  }

  // DELETE request
  Future<Response> delete(String endpoint, {dynamic data}) async {
    try {
      return await dio.delete(endpoint, data: data);
    } catch (e) {
      throw Exception(e);
    }
  }
}
