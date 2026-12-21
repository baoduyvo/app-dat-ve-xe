package doan.cuoiky.nhom1.dao.entities.group9;

import com.vladmihalcea.hibernate.type.json.JsonType;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "notifications_seq",
    sequenceName = "notifications_sequence",
    allocationSize = 1)
public class Notification extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notifications_seq")
  @Column(name = "notifications_id")
  private Long id;

  @Column(name = "type", nullable = false)
  private String type;

  @Column(name = "title", nullable = false)
  private String title;

  @Column(name = "message", nullable = false)
  private String message;

  @Type(JsonType.class)
  @Column(name = "data")
  private String data;

  @Column(name = "is_read")
  private boolean isRead;

  @Column(name = "send_at")
  private Instant sendAt;

  @Column(name = "read_at")
  private Instant readAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
