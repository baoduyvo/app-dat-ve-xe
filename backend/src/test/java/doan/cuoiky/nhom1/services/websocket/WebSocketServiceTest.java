package doan.cuoiky.nhom1.services.websocket;

import static org.mockito.Mockito.verify;

import doan.cuoiky.nhom1.dtos.websocket.SeatStatusUpdateMessage;
import doan.cuoiky.nhom1.dtos.websocket.SeatUpdateBatchMessage;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.messaging.simp.SimpMessagingTemplate;

class WebSocketServiceTest extends MockitoTestBase {
  @Mock SimpMessagingTemplate template;
  @InjectMocks WebSocketService service;

  @Test
  void sendsToExpectedTopics() {
    SeatStatusUpdateMessage one = new SeatStatusUpdateMessage();
    SeatUpdateBatchMessage batch = SeatUpdateBatchMessage.builder().seats(List.of(one)).build();
    service.broadcastSeatUpdate(5L, one);
    service.broadcastSeatBatchUpdate(5L, batch);
    service.sendToUser("a@test.vn", "/queue", "hi");
    verify(template).convertAndSend("/topic/trip/5/seats", one);
    verify(template).convertAndSend("/topic/trip/5/seats/batch", batch);
    verify(template).convertAndSendToUser("a@test.vn", "/queue", "hi");
  }
}
