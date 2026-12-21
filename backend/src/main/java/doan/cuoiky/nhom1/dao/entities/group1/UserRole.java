package doan.cuoiky.nhom1.dao.entities.group1;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "user_roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "user_role_seq", sequenceName = "user_role_sequence", allocationSize = 1)
public class UserRole {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_role_seq")
  @Column(name = "user_roles_id")
  private Long id;

  @Column(name = "assigned_at", updatable = false, nullable = false)
  private Instant assignedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  @JsonIgnore
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "assigned_by")
  private User assignedBy;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "role_id", nullable = false)
  @JsonIgnore
  private Role role;
}
