package doan.cuoiky.nhom1.dao.entities.group9;

import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "notification_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "notification_templates_seq",
    sequenceName = "notification_templates_sequence",
    allocationSize = 1)
public class NotificationTemplate extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notification_templates_seq")
  @Column(name = "notification_templates_id")
  private Long id;

  @Column(name = "code", nullable = false)
  private String code;

  @Column(name = "type", nullable = false)
  private String type;

  @Column(name = "subject")
  private String subject;

  @Column(name = "body", nullable = false)
  private String body;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "variables")
  private String variables;

  @Column(name = "active")
  private Boolean active;
}
