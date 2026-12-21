package doan.cuoiky.nhom1.dtos.reponse.points;

import lombok.Data;

@Data
public class PointResponseDTO {
  private Long id;
  private String name;
  private String address;
  private Integer order;
}
