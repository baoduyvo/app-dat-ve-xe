package doan.cuoiky.nhom1.services.websocket;

import doan.cuoiky.nhom1.dtos.websocket.SeatStatusUpdateMessage;
import doan.cuoiky.nhom1.dtos.websocket.SeatUpdateBatchMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketService {
  private final SimpMessagingTemplate messagingTemplate;

  /** Broadcast seat update to all users watching a specific trip */
  public void broadcastSeatUpdate(Long tripId, SeatStatusUpdateMessage message) {

    String destination = "/topic/trip/" + tripId + "/seats";
    messagingTemplate.convertAndSend(destination, message);
    log.info("Broadcast seat update to {}: {}", destination, message);
  }

  /** Broadcast batch seat updates */
  public void broadcastSeatBatchUpdate(Long tripId, SeatUpdateBatchMessage batch) {

    String destination = "/topic/trip/" + tripId + "/seats/batch";
    messagingTemplate.convertAndSend(destination, batch);
    log.info("Broadcast batch update to {}: {} seats", destination, batch.getSeats().size());
  }

  /** Send message to specific user */
  public void sendToUser(String userEmail, String destination, Object message) {

    messagingTemplate.convertAndSendToUser(userEmail, destination, message);
    log.info("Send to user {}: {}", userEmail, message);
  }
}
