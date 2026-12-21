import 'package:dio/dio.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/config/app_environment_config.dart';
import 'package:vexeviet/common/constants/app_const.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/models/token/token_response.dart';
import 'package:vexeviet/common/storage/token_storage.dart';
import 'dart:async';

@LazySingleton()
class BaseApiClient {
  final Dio _dio;
  final TokenStorage _tokenStorage;
  bool _isRefreshing = false;
  final List<Completer<void>> _refreshQueue = [];
  Function? _onTokenExpired;

  BaseApiClient({TokenStorage? tokenStorage})
      : _tokenStorage = tokenStorage ?? SecureTokenStorage(),
        _dio = Dio(
          BaseOptions(
            baseUrl: AppEnvironmentConfig.currentBaseUrl,
            connectTimeout: AppConst.timeout,
            receiveTimeout: AppConst.timeout,
            headers: AppConst.defaultHeaders,
          ),
        ) {
    _dio.interceptors.add(
      InterceptorsWrapper(
        onRequest: (options, handler) async {
          final tokenResponse = await _tokenStorage.getValidTokens();

          if (tokenResponse != null) {
            await _addAuthTokenToRequest(options, tokenResponse);
          } else {
            LoggerHelper.warning(
              'No valid tokens found. Request will be sent without auth token: ${options.uri}',
            );
          }

          LoggerHelper.info(
            '➡️ REQUEST [${options.method}] => PATH: ${options.uri}',
          );
          LoggerHelper.info('Headers: ${options.headers}');
          LoggerHelper.info('Query Parameters: ${options.queryParameters}');
          LoggerHelper.info('Body: ${options.data}');
          handler.next(options);
        },
        onResponse: (response, handler) {
          LoggerHelper.info(
            '✅ RESPONSE [${response.statusCode}] => PATH: ${response.requestOptions.uri}',
          );
          handler.next(response);
        },
        onError: (DioException e, handler) async {
          final request = e.requestOptions;
          LoggerHelper.error(
            '❌ ERROR [${e.response?.statusCode}] => PATH: ${request.uri}',
            e,
            e.stackTrace,
          );
          
          if (e.response != null) {
            LoggerHelper.info('Error Response Data: ${e.response?.data}');
          }

          // Handle 401 Unauthorized
          if (e.response?.statusCode == 401) {
            await _handle401Error(e, handler);
            return;
          }

          handler.next(e);
        },
      ),
    );
  }

  /// Handle 401 Unauthorized errors with token refresh
  Future<void> _handle401Error(
    DioException error,
    ErrorInterceptorHandler handler,
  ) async {
    final request = error.requestOptions;

    // Avoid refresh loop
    if (_isRefreshing) {
      LoggerHelper.warning('Token refresh already in progress, queuing request');
      await _waitForRefresh();
      
      // Retry request after refresh completes
      try {
        final newToken = await _tokenStorage.getTokens();
        if (newToken != null && newToken.isAccessTokenValid) {
          request.headers['Authorization'] = 'Bearer ${newToken.accessToken}';
          final retryResponse = await _dio.fetch(request);
          handler.resolve(retryResponse);
          return;
        }
      } catch (e) {
        LoggerHelper.error('Failed to retry after queued refresh: $e');
      }
      
      handler.next(error);
      return;
    }

    LoggerHelper.warning('Received 401 Unauthorized. Attempting to refresh token...');

    try {
      final tokenResponse = await _tokenStorage.getValidTokens();
      
      if (tokenResponse == null) {
        LoggerHelper.warning('No tokens found. Notifying token expired.');
        await _handleTokenExpiration();
        handler.next(error);
        return;
      }

      // Attempt token refresh
      await _handleTokenRefresh(tokenResponse);
      
      // Retry original request with new token
      final newToken = await _tokenStorage.getTokens();
      if (newToken != null && newToken.isAccessTokenValid) {
        request.headers['Authorization'] = 'Bearer ${newToken.accessToken}';
        LoggerHelper.info('Retrying request with refreshed token');
        final retryResponse = await _dio.fetch(request);
        handler.resolve(retryResponse);
        return;
      }
      
      LoggerHelper.warning('Failed to get valid tokens after refresh');
      await _handleTokenExpiration();
      handler.next(error);
      
    } catch (refreshError) {
      LoggerHelper.error('Failed to refresh token: $refreshError');
      await _handleTokenExpiration();
      handler.next(error);
    }
  }

  /// Wait for ongoing refresh to complete
  Future<void> _waitForRefresh() async {
    final completer = Completer<void>();
    _refreshQueue.add(completer);
    await completer.future;
  }

  /// Handle token expiration - clear tokens and notify
  Future<void> _handleTokenExpiration() async {
    try {
      // IMPORTANT: Only delete access token, keep biometric data
      // This allows user to quickly re-login with biometric
      await _tokenStorage.deleteAccessTokenOnly();
      LoggerHelper.info('Access token cleared - biometric data preserved');
      
      _notifyTokenExpired();
    } catch (e) {
      LoggerHelper.error('Failed to handle token expiration: $e');
    }
  }

  void setTokenExpiredCallback(Function callback) {
    _onTokenExpired = callback;
  }

  void _notifyTokenExpired() {
    LoggerHelper.info('Notifying token expired');
    _onTokenExpired?.call();
  }

  Future<void> _addAuthTokenToRequest(
    RequestOptions options,
    TokenResponse tokenResponse,
  ) async {
    try {
      if (tokenResponse.isAccessTokenValid) {
        LoggerHelper.info(
          'Access token valid for ${(tokenResponse.timeUntilAccessTokenExpires / 60).round()} minutes',
        );
        LoggerHelper.info(
          'Refresh token valid for ${(tokenResponse.timeUntilRefreshTokenExpires / 60).round()} minutes',
        );
        options.headers['Authorization'] = 'Bearer ${tokenResponse.accessToken}';
      } else {
        LoggerHelper.warning(
          'Access token expired. Attempting to refresh for: ${options.uri}',
        );
        
        if (tokenResponse.isRefreshTokenValid) {
          await _handleTokenRefresh(tokenResponse);
          final newTokenResponse = await _tokenStorage.getTokens();
          
          if (newTokenResponse != null && newTokenResponse.isAccessTokenValid) {
            options.headers['Authorization'] = 'Bearer ${newTokenResponse.accessToken}';
            LoggerHelper.info('Added refreshed token to request');
          } else {
            LoggerHelper.warning('Failed to refresh token, request will proceed without auth');
          }
        } else {
          LoggerHelper.warning(
            'Both tokens expired. Clearing access token, preserving biometric.',
          );
          await _handleTokenExpiration();
        }
      }
    } catch (e) {
      LoggerHelper.error('Failed to add auth token to request: $e');
    }
  }

  Future<void> _handleTokenRefresh(TokenResponse currentTokens) async {
    // Prevent concurrent refresh attempts
    if (_isRefreshing) {
      LoggerHelper.info('Refresh already in progress, waiting...');
      await _waitForRefresh();
      return;
    }

    _isRefreshing = true;

    try {
      if (!currentTokens.isRefreshTokenValid) {
        throw Exception('Refresh token is expired');
      }

      LoggerHelper.info('Refreshing token using refresh token');

      final refreshDio = Dio(
        BaseOptions(
          baseUrl: AppEnvironmentConfig.currentBaseUrl,
          headers: {'Authorization': 'Bearer ${currentTokens.refreshToken}'},
        ),
      );

      final response = await refreshDio.put(AppEndpoint.refreshToken);

      if (response.statusCode == 200 &&
          (response.data['success'] == true ||
              response.data['isSuccess'] == true)) {
        LoggerHelper.info('Token refresh successful');

        // Extract data from response
        final data = response.data['data'] ?? response.data;
        final newTokens = TokenResponse.fromJson({
          'accessToken': data['accessToken'],
          'refreshToken': data['refreshToken'],
          'expires': data['expires'],
        });

        await _tokenStorage.saveTokens(newTokens);
        LoggerHelper.info('New tokens saved successfully');

        // Complete all queued requests
        for (final completer in _refreshQueue) {
          if (!completer.isCompleted) {
            completer.complete();
          }
        }
        _refreshQueue.clear();
      } else {
        throw Exception('Failed to refresh token: ${response.data}');
      }
    } catch (e) {
      LoggerHelper.error('Token refresh failed: $e');

      // Complete all queued requests with error
      for (final completer in _refreshQueue) {
        if (!completer.isCompleted) {
          completer.completeError(e);
        }
      }
      _refreshQueue.clear();

      // Handle token expiration (soft logout)
      await _handleTokenExpiration();
      rethrow;
    } finally {
      _isRefreshing = false;
    }
  }

  Future<Response> get(
    String endpoint, {
    Map<String, dynamic>? queryParameters,
    Options? options,
  }) async {
    try {
      return await _dio.get(
        endpoint,
        queryParameters: queryParameters,
        options: options,
      );
    } on DioException catch (e) {
      throw _handleDioError(e);
    }
  }

  Future<Response> post(
    String endpoint, {
    Object? data,
    Options? options,
    Map<String, dynamic>? queryParameters,
  }) async {
    try {
      return await _dio.post(
        endpoint,
        data: data,
        options: options,
        queryParameters: queryParameters,
      );
    } on DioException catch (e) {
      throw _handleDioError(e);
    }
  }

  Future<Response> put(
    String endpoint, {
    Object? data,
    Options? options,
  }) async {
    try {
      return await _dio.put(endpoint, data: data, options: options);
    } on DioException catch (e) {
      throw _handleDioError(e);
    }
  }

  Future<Response> patch(
    String endpoint, {
    Object? data,
    Options? options,
  }) async {
    try {
      return await _dio.patch(endpoint, data: data, options: options);
    } on DioException catch (e) {
      throw _handleDioError(e);
    }
  }

  Future<Response> delete(String endpoint, {Map<String, dynamic>? data}) async {
    try {
      return await _dio.delete(endpoint, data: data);
    } on DioException catch (e) {
      throw _handleDioError(e);
    }
  }

  /// Handle DioException and extract error message
  String _handleDioError(DioException error) {
    if (error.response != null && error.response?.data != null) {
      final data = error.response!.data;

      if (data is Map<String, dynamic>) {
        // Backend returns JSON with message
        if (data['message'] != null) return data['message'].toString();
        if (data['error'] != null) return data['error'].toString();
      } else if (data is String) {
        return data.contains('Exception: ')
            ? data.replaceAll('Exception: ', '')
            : data;
      }
    }

    // Fallback to error message
    return error.message ?? 'Unknown error occurred';
  }
}