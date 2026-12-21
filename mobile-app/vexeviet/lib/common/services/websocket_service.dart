import 'dart:convert';
import 'package:injectable/injectable.dart';
import 'package:stomp_dart_client/stomp_dart_client.dart';
import 'package:vexeviet/common/config/app_environment_config.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/models/websocket/seat_status_update_message.dart';
import 'package:vexeviet/common/models/websocket/seat_update_batch_message.dart';

@singleton
class WebSocketService {
  StompClient? _stompClient;
  String? _wsUrl;

  StompUnsubscribe? _singleSeatSub;
  StompUnsubscribe? _batchSeatSub;

  // Callbacks
  Function(SeatStatusUpdateMessage)? onSeatUpdate;
  Function(SeatUpdateBatchMessage)? onBatchUpdate;

  bool get isConnected => _stompClient?.connected ?? false;

  void connect() {
    if (_stompClient?.connected ?? false) {
      LoggerHelper.info('WebSocket already connected');
      return;
    }

    _wsUrl = wsUrl;

    _stompClient = StompClient(
      config: StompConfig(
        url: _wsUrl ?? '',
        onConnect: _onConnect,
        onWebSocketError: (error) {
          LoggerHelper.error('WebSocket error: $error');
        },
        onStompError: (frame) {
          LoggerHelper.error('Stomp error: ${frame.body}');
        },
        onDisconnect: (frame) {
          LoggerHelper.info('WebSocket disconnected');
        },
        reconnectDelay: const Duration(seconds: 5),
      ),
    );

    _stompClient?.activate();
  }

  void _onConnect(StompFrame frame) {
    LoggerHelper.info('WebSocket connected successfully');
  }

  void subscribeToTripSeats(int tripId) {
    if (!isConnected) {
      LoggerHelper.error('Cannot subscribe: WebSocket not connected');
      connect();
      // Wait a bit then subscribe
      Future.delayed(const Duration(milliseconds: 500), () {
        _doSubscribe(tripId);
      });
      return;
    }

    _doSubscribe(tripId);
  }

  void _doSubscribe(int tripId) {
    // Subscribe to single seat updates
    _singleSeatSub = _stompClient?.subscribe(
      destination: '/topic/trip/$tripId/seats',
      callback: (frame) {
        if (frame.body == null) return;

        try {
          final json = jsonDecode(frame.body!);
          final message = SeatStatusUpdateMessage.fromJson(json);
          onSeatUpdate?.call(message);
          LoggerHelper.info('Received seat update: ${message.seatNumber}');
        } catch (e) {
          LoggerHelper.error('Error parsing seat update: $e');
        }
      },
    );

    // Subscribe to batch updates
    _batchSeatSub = _stompClient?.subscribe(
      destination: '/topic/trip/$tripId/seats/batch',
      callback: (frame) {
        if (frame.body == null) return;

        try {
          final json = jsonDecode(frame.body!);
          final message = SeatUpdateBatchMessage.fromJson(json);
          onBatchUpdate?.call(message);
          LoggerHelper.info(
            'Received batch update: ${message.seats.length} seats',
          );
        } catch (e) {
          LoggerHelper.error('Error parsing batch update: $e');
        }
      },
    );

    LoggerHelper.info('Subscribed to trip $tripId seat updates');
  }

  void unsubscribeFromTripSeats() {
    _singleSeatSub?.call();
    _batchSeatSub?.call();

    _singleSeatSub = null;
    _batchSeatSub = null;

    LoggerHelper.info('Unsubscribed from trip seat updates');
  }

  void disconnect() {
    _stompClient?.deactivate();
    _stompClient = null;
    LoggerHelper.info('WebSocket disconnected');
  }

  String get wsUrl {
    String url;
    final httpUrl = AppEnvironmentConfig.currentBaseUrl;
    if (httpUrl.startsWith('https')) {
      url = '${httpUrl.replaceFirst('https', 'wss')}/ws';
    } else {
      url = '${httpUrl.replaceFirst('http', 'ws')}/ws';
    }
    return url;
  }

  void dispose() {
    disconnect();
  }
}
