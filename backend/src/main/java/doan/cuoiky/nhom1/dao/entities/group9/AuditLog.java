package doan.cuoiky.nhom1.dao.entities.group9;

import com.vladmihalcea.hibernate.type.json.JsonType;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.util.Map;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "audit_logs_seq",
    sequenceName = "audit_logs_sequence",
    allocationSize = 1)
public class AuditLog extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "audit_logs_seq")
  @Column(name = "audit_logs_id")
  private Long id;

  @Column(name = "entity_type", nullable = false)
  private String entityType;

  @Column(name = "entity_id", nullable = false)
  private Long entityId;

  @Column(name = "action", nullable = false)
  private String action;

  @Type(JsonType.class)
  @Column(name = "old_value")
  private Map<String, Object> oldValue;

  @Type(JsonType.class)
  @Column(name = "new_value")
  private Map<String, Object> newValue;

  @Column(name = "ip_address")
  private String ipAddress;

  @Column(name = "user_agent")
  private String userAgent;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
