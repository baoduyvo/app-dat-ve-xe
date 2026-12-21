package doan.cuoiky.nhom1.dao.entities.group1;

import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import doan.cuoiky.nhom1.shared.enums.auth.TokenType;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "token_seq", sequenceName = "token_sequence", allocationSize = 1)
public class Token extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "token_seq")
  @Column(name = "token_id")
  private Long id;

  @Column(name = "token_value", nullable = false)
  private String tokenValue;

  @Enumerated(EnumType.STRING)
  @Column(name = "token_type", nullable = false)
  private TokenType type;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  @Builder.Default
  @Column(name = "is_revoked", nullable = false)
  private boolean isRevoked = false;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  /** Số lần đã nhập mã, chỉ dùng cho mã 6 số gửi qua email. */
  @Builder.Default
  @Column(name = "attempts", nullable = false)
  private int attempts = 0;

  @Column(name = "metadata")
  private String metadata;
}
