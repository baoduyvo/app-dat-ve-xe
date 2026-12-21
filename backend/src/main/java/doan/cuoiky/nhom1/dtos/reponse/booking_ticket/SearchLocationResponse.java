package doan.cuoiky.nhom1.dtos.reponse.booking_ticket;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchLocationResponse {

  private Long id;
  private String locationName;
}
