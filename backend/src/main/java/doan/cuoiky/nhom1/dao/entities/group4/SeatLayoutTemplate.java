package doan.cuoiky.nhom1.dao.entities.group4;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "seat_layout_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SeatLayoutTemplate {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seat_layout_templates_seq_gen")
  @SequenceGenerator(
      name = "seat_layout_templates_seq_gen",
      sequenceName = "seat_layout_templates_seq",
      allocationSize = 1)
  @Column(name = "seat_layout_templates_id")
  private Long id;

  @Column(name = "code")
  private String code;

  @Column(name = "name")
  private String name;

  @Column(name = "total_seats")
  private Integer totalSeats;

  @Column(name = "floor_count")
  private Integer floorCount;

  @JsonIgnore
  @Builder.Default
  @OneToMany(mappedBy = "layout", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SeatTemplate> templates = new ArrayList<>();
}
