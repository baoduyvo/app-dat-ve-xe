package doan.cuoiky.nhom1.dao.entities.shared;

import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@MappedSuperclass
@NoArgsConstructor
@SuperBuilder
public abstract class BaseEntity<T> implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  @Column(name = "created_at", updatable = false, nullable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Version
  @Column(name = "version", nullable = false)
  private int version;

  @Column(name = "uuid", nullable = false, updatable = false)
  private UUID uuid;

  @Builder.Default
  @Column(name = "is_deleted", nullable = false)
  private boolean isDeleted = false;

  public abstract T getId();

  @PrePersist
  private void prePersist() {
    if (this.uuid == null) uuid = UUID.randomUUID();
    if (this.createdAt == null) createdAt = Instant.now();
    if (this.updatedAt == null) updatedAt = Instant.now();
  }

  @PreUpdate
  private void preUpdate() {
    this.updatedAt = Instant.now();
  }

  @PreRemove
  private void preRemove() {
    this.updatedAt = Instant.now();
  }

  public boolean isDeleted() {
    return isDeleted;
  }

  public void markDeleted() {
    this.isDeleted = true;
  }
}
