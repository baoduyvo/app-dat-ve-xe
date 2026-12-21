package doan.cuoiky.nhom1.dao.entities.group5;

import doan.cuoiky.nhom1.dao.entities.group2.Driver;
import doan.cuoiky.nhom1.dao.entities.shared.BaseEntity;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "trip_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SequenceGenerator(
    name = "trip_assignments_seq",
    sequenceName = "trip_assignments_sequence",
    allocationSize = 1)
public class TripAssignment extends BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "trip_assignments_seq")
  @Column(name = "trip_assignments_id")
  private Long id;

  @Column(name = "assignment_status")
  private String assignmentStatus;

  @Column(name = "assigned_at")
  private Instant assignedAt;

  @Column(name = "accepted_at")
  private Instant acceptedAt;

  @Column(name = "started_at")
  private Instant startedAt;

  @Column(name = "completed_at")
  private Instant completedAt;

  @Column(name = "notes")
  private String notes;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "trips_id", nullable = false)
  private Trip trip;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "drivers_id", nullable = false)
  private Driver driver;
}
