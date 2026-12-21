package doan.cuoiky.nhom1.dao.entities.group1;

import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import doan.cuoiky.nhom1.shared.enums.auth.ActionType;
import doan.cuoiky.nhom1.shared.enums.auth.ResourceType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "permissions")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@SequenceGenerator(
    name = "permission_seq",
    sequenceName = "permission_sequence",
    allocationSize = 1)
public class Permission extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "permission_seq")
  @Column(name = "permission_id")
  private Long id;

  @Column(name = "code", nullable = false)
  private String code;

  @Enumerated(EnumType.STRING)
  @Column(name = "action", nullable = false)
  private ActionType action;

  @Enumerated(EnumType.STRING)
  @Column(name = "resource", nullable = false)
  private ResourceType resource;

  public static String buildCode(ActionType action, ResourceType resource) {
    return action.name() + "_" + resource.name();
  }
}
