package doan.cuoiky.nhom1.dao.entities.group1;

import com.fasterxml.jackson.annotation.JsonIgnore;
import doan.cuoiky.nhom1.dao.entities.group2.Driver;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.entities.group6.Ticket;
import doan.cuoiky.nhom1.dao.entities.group8.Review;
import doan.cuoiky.nhom1.dao.entities.group8.UserLoyalty;
import doan.cuoiky.nhom1.dao.entities.group9.AuditLog;
import doan.cuoiky.nhom1.dao.entities.group9.Notification;
import doan.cuoiky.nhom1.dao.entities.group9.SystemSetting;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
// import doan.cuoiky.nhom1.dao.entities.group1.Token;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import doan.cuoiky.nhom1.shared.util.EmailUtils;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(name = "user_seq", sequenceName = "user_sequence", allocationSize = 1)
public class User extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
  @Column(name = "user_id")
  private Long id;

  @Column(name = "user_name")
  private String userName;

  @Column(name = "email", nullable = false)
  private String email;

  @Column(name = "phone_number")
  private String phoneNumber;

  @Column(name = "password_hash")
  private String passwordHash;

  @Column(name = "full_name")
  private String fullName;

  @Builder.Default
  @Column(name = "avatar_url")
  private String avatarUrl = "default.png";

  @Builder.Default
  @Column(name = "is_email_verified")
  private boolean isEmailVerified = false;

  @Builder.Default
  @Column(name = "is_phone_verified")
  private boolean isPhoneVerified = false;

  @Builder.Default
  @Column(name = "is_active")
  private Boolean isActive = true;

  @Column(name = "last_login")
  private Instant lastLogin;

  @Builder.Default
  @ManyToMany
  @JoinTable(
      name = "user_roles",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<Role> roles = new HashSet<>();

  @Builder.Default
  @OneToMany(
      mappedBy = "user",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY)
  @JsonIgnore
  private Set<UserRole> userRolesAssigned = new HashSet<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Token> tokens = new ArrayList<>();

  @OneToOne(
      mappedBy = "user",
      fetch = FetchType.LAZY,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  private Operator operator;

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Booking> bookings = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SystemSetting> systemSettings = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SeatInstance> seatInstances = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Driver> drivers = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Ticket> tickets = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<AuditLog> auditLogs = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Review> reviews = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Notification> notifications = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<UserLoyalty> userLoyalties = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "processedByUser", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Refund> processedRefunds = new ArrayList<>();

  @Builder.Default
  @OneToMany(mappedBy = "requestedByUser", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Refund> requestedByUsers = new ArrayList<>();

  @PrePersist
  @PreUpdate
  void normalizeEmail() {
    email = EmailUtils.normalize(email);
  }

  /** Tài khoản đã xóa hoặc đang bị khóa thì không được đăng nhập và gọi API. */
  public boolean hasAccess() {
    return !isDeleted() && !Boolean.FALSE.equals(isActive);
  }

  public boolean hasRole(DefaultRoleName roleName) {
    return roles.stream()
        .map(Role::getRoleName)
        .anyMatch(r -> r.equalsIgnoreCase(roleName.toString()));
  }
}
